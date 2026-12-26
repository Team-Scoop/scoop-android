package com.hachiware.scoop.feature.intake.demo.lab

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ColorSpace
import android.graphics.ImageDecoder
import androidx.core.net.toUri
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.ByteBufferExtractor
import com.google.mediapipe.tasks.components.containers.NormalizedKeypoint
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.interactivesegmenter.InteractiveSegmenter
import com.google.mediapipe.tasks.vision.interactivesegmenter.InteractiveSegmenterOptions
import com.google.mediapipe.tasks.vision.interactivesegmenter.Stroke
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.measureTimedValue

// :feature:intake:impl이 assets에 담는 모델이다.
private const val ModelAssetPath = "interactive_segmentation.task"
private const val MaxImageSide = 2048

private const val CropMarginRatio = 0.1f

// 자른 영역이 사진의 이 비율보다 넓으면 확대 효과가 작으므로 2차 분할을 건너뛴다.
private const val MaxCropAreaRatio = 0.6f

// 구멍 채우기를 꺼도 이보다 작은 구멍은 잡티로 보고 후처리에서 메운다(객체 넓이에 대한 비율).
private const val NoiseHoleAreaRatio = 0.01f

// 1차 마스크를 이 개수의 칸으로 나눠, 칸 가운데가 확실한 객체나 배경이면 2차 분할의 힌트로 쓴다.
private const val HintGridSize = 6
private const val HintThreshold = 0.9f
private const val BackgroundHintThreshold = 0.05f

// 색으로 찾은 객체를 다듬을 때 자르는 여백과, 객체와 배경을 가리키는 점의 개수.
private const val ColorCropMarginRatio = 0.12f
private const val ColorHintGridSize = 8
private const val BackdropHintCount = 5

/** 1차에서 객체를 찾는 방법. */
internal enum class CutoutMethod(val label: String) {
    /** 배경이 투명하거나 단색·그라데이션이면 색으로, 아니면 모델로 찾는다. */
    Auto(label = "자동"),
    Color(label = "색으로"),
    Model(label = "모델로"),
}

/** 실제로 쓴 방법. */
internal enum class CutoutSource(val label: String) {
    Transparency(label = "투명도"),
    Color(label = "색"),
    ColorAndModel(label = "색 → 모델"),
    Model(label = "모델"),
    ModelTwice(label = "모델 → 모델"),
}

internal data class CutoutOptions(
    val method: CutoutMethod = CutoutMethod.Auto,
    val isRefineEnabled: Boolean = true,
    val isMaskHintEnabled: Boolean = true,
    val isPostProcessEnabled: Boolean = true,
    /** 접시 위 음식처럼 객체 위에 놓인 물체까지 함께 잘라 낸다. */
    val isHoleFillEnabled: Boolean = true,
)

internal data class StageTime(val label: String, val duration: Duration)

/**
 * @property crop 2차 분할에 넣은 영역. 건너뛰었으면 null
 * @property agreement 1차와 2차 마스크의 겹침 정도. 건너뛰었으면 null
 */
internal class CutoutResult(
    val source: CutoutSource,
    val coarseMask: Mask,
    val finalMask: Mask,
    val bounds: PixelRect,
    val crop: PixelRect?,
    val agreement: Float?,
    val cutout: Bitmap,
    val times: List<StageTime>,
)

internal class Preparation(val backdropKind: BackdropKind, val times: List<StageTime>)

/** 2차 분할에서 객체나 배경의 위치를 모델에 알려 주는 점. */
private class Hint(val point: PromptPoint, val isPositive: Boolean)

/** 가리킨 객체를 배경에 맞는 방법으로 대략 찾고, 필요하면 확대해 다듬은 뒤 잘라 낸다. 단계별 시간도 잰다. */
internal class CutoutPipeline @Inject constructor(
    @ApplicationContext private val context: Context,
) : AutoCloseable {
    // 태스크는 setImage 상태를 가지며 동시 호출을 보장하지 않으므로 한 번에 하나씩 실행한다.
    private val dispatcher = Dispatchers.Default.limitedParallelism(parallelism = 1)

    // 2차 분할의 setImage가 사진 전체의 분석 결과를 지우지 않도록 태스크를 나눈다.
    private var fullSegmenter: InteractiveSegmenter? = null
    private var cropSegmenter: InteractiveSegmenter? = null

    private var backdropImage: Bitmap? = null
    private var backdrop: Backdrop? = null
    private var pieces: Pieces? = null

    // fullSegmenter가 분석을 마친 사진.
    private var analyzedImage: Bitmap? = null

    /** EXIF 방향을 적용하고 긴 변을 [MaxImageSide] 이하로 줄여 읽는다. */
    suspend fun loadImage(imageUri: String): Bitmap = withContext(context = Dispatchers.IO) {
        val source = ImageDecoder.createSource(context.contentResolver, imageUri.toUri())
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
            val scale = MaxImageSide.toFloat() / max(a = info.size.width, b = info.size.height)
            if (scale < 1f) {
                decoder.setTargetSize(
                    (info.size.width * scale).roundToInt().coerceAtLeast(minimumValue = 1),
                    (info.size.height * scale).roundToInt().coerceAtLeast(minimumValue = 1),
                )
            }
        }
        // MediaPipe는 ARGB_8888 비트맵만 받는다.
        if (bitmap.config == Bitmap.Config.ARGB_8888) {
            bitmap
        } else {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        }
    }

    /** 탭하기 전에 끝낼 수 있는 일을 미리 한다. */
    suspend fun prepare(image: Bitmap, method: CutoutMethod): Preparation =
        withContext(context = dispatcher) {
            val times = mutableListOf<StageTime>()
            if (fullSegmenter == null || cropSegmenter == null) {
                times.measure(label = "모델 2개 준비") {
                    fullSegmenter = fullSegmenter ?: createSegmenter()
                    cropSegmenter = cropSegmenter ?: createSegmenter()
                }
            }
            ensureActive()
            val backdrop = backdropOf(image = image, times = times)
            ensureActive()
            if (method.isModelUsed(kind = backdrop.kind)) {
                analyzeOnce(image = image, times = times)
            } else {
                piecesOf(backdrop = backdrop, times = times)
            }
            Preparation(backdropKind = backdrop.kind, times = times)
        }

    /**
     * 객체를 잘라 낸다. [prepare]에서 하지 않은 분석이 필요하면 이때 한다.
     *
     * @return 객체를 찾지 못하면 null
     */
    suspend fun extract(
        image: Bitmap,
        prompt: Prompt,
        options: CutoutOptions,
    ): CutoutResult? = withContext(context = dispatcher) {
        val times = mutableListOf<StageTime>()
        val backdrop = backdropOf(image = image, times = times)
        if (options.method.isModelUsed(kind = backdrop.kind)) {
            analyzeOnce(image = image, times = times)
            extractWithModel(image = image, prompt = prompt, options = options, times = times)
        } else {
            extractFromBackdrop(
                image = image,
                backdrop = backdrop,
                prompt = prompt,
                options = options,
                times = times,
            )
        }
    }

    private fun backdropOf(image: Bitmap, times: MutableList<StageTime>): Backdrop {
        backdrop?.takeIf { backdropImage === image }?.let { return it }
        pieces = null
        return times.measure(label = "배경 확인") {
            val pixels = IntArray(size = image.width * image.height)
            image.getPixels(pixels, 0, image.width, 0, 0, image.width, image.height)
            analyzeBackdrop(pixels = pixels, width = image.width, height = image.height)
        }.also {
            backdropImage = image
            backdrop = it
        }
    }

    private fun piecesOf(backdrop: Backdrop, times: MutableList<StageTime>): Pieces =
        pieces ?: times.measure(label = "배경 지우기") { backdrop.objects.toPieces() }
            .also { pieces = it }

    private fun analyzeOnce(image: Bitmap, times: MutableList<StageTime>) {
        if (analyzedImage === image) return
        times.measure(label = "전체 분석") { checkNotNull(value = fullSegmenter).analyze(image = image) }
        analyzedImage = image
    }

    /** 배경을 뺀 조각 중 가리킨 것을 고르고, 한 물체이면 모델로 경계를 다듬는다. */
    private fun CoroutineScope.extractFromBackdrop(
        image: Bitmap,
        backdrop: Backdrop,
        prompt: Prompt,
        options: CutoutOptions,
        times: MutableList<StageTime>,
    ): CutoutResult? {
        val pieces = piecesOf(backdrop = backdrop, times = times)
        ensureActive()
        val labels = times.measure(label = "조각 고르기") { pieces.select(prompt = prompt) }
        if (labels.isEmpty()) return null
        val selected = times.measure(label = "마스크 생성") { pieces.toMask(selected = labels) }

        val isTransparent = backdrop.kind == BackdropKind.Transparent
        val firstCrop = selected.objectBounds()
            ?.expand(
                ratio = ColorCropMarginRatio,
                imageWidth = image.width,
                imageHeight = image.height,
            )
            ?.takeIf {
                options.isRefineEnabled && !isTransparent && pieces.isSingleObject(selected = labels)
            }
        val refine = { area: PixelRect ->
            refineFromColor(
                image = image,
                crop = area,
                selected = selected,
                options = options,
                times = times,
            )
        }
        val firstRefined = firstCrop?.let(block = refine)
        // 흰 배경의 흰 접시처럼 색으로 놓친 부분이 크면 영역 끝에서 잘리므로 한 번만 넓혀 다시 한다.
        val widerCrop = firstRefined?.objectBounds()
            ?.takeIf {
                it.isClippedBy(
                    rect = firstCrop,
                    imageWidth = image.width,
                    imageHeight = image.height,
                )
            }
            ?.expand(
                ratio = ColorCropMarginRatio,
                imageWidth = image.width,
                imageHeight = image.height,
            )
        ensureActive()
        val crop = widerCrop ?: firstCrop
        val refined = widerCrop?.let(block = refine) ?: firstRefined
        return times.toResult(
            source = when {
                isTransparent -> CutoutSource.Transparency
                refined != null -> CutoutSource.ColorAndModel
                else -> CutoutSource.Color
            },
            image = image,
            coarseMask = selected,
            finalMask = refined ?: selected,
            crop = crop,
            agreement = refined?.overlapWith(other = selected),
        )
    }

    /** @return 사진 크기의 마스크 */
    private fun refineFromColor(
        image: Bitmap,
        crop: PixelRect,
        selected: Mask,
        options: CutoutOptions,
        times: MutableList<StageTime>,
    ): Mask {
        val segmenter = checkNotNull(value = cropSegmenter)
        val cropped = Bitmap.createBitmap(image, crop.left, crop.top, crop.width, crop.height)
        times.measure(label = "2차 분석") { segmenter.analyze(image = cropped) }

        val inner = selected.innerPoints(rect = crop, gridSize = ColorHintGridSize)
        val hints = inner.map { it.toHint(crop = crop, isPositive = true) } +
                selected.backdropPoints(crop = crop)
                    .map { it.toHint(crop = crop, isPositive = false) }
        val refined = times.measure(label = "2차 분할") {
            segmenter.segment(image = cropped, strokes = hints.map { it.toStroke() })
        }
        return times.measure(label = "후처리") {
            refined.postProcess(
                options = options,
                seeds = inner.mapNotNull { it.relativeTo(rect = crop) },
            ).placeAt(rect = crop, width = image.width, height = image.height)
        }
    }

    /** 사진 전체에서 모델로 찾고, 찾은 영역을 확대해 한 번 더 찾는다. */
    private fun CoroutineScope.extractWithModel(
        image: Bitmap,
        prompt: Prompt,
        options: CutoutOptions,
        times: MutableList<StageTime>,
    ): CutoutResult? {
        val seeds = prompt.seeds(imageWidth = image.width, imageHeight = image.height)

        val coarse = times.measure(label = "1차 분할") {
            checkNotNull(value = fullSegmenter).segment(
                image = image,
                strokes = listOf(
                    element = prompt.toStroke(
                        points = prompt.densePoints(
                            imageWidth = image.width,
                            imageHeight = image.height,
                        ),
                    ),
                ),
            )
        }
        ensureActive()

        // 확대할 영역은 후처리 설정과 관계없이 고른 조각만 보고 정한다.
        val selected = times.measure(label = "영역 계산") { coarse.keepSelected(seeds = seeds) }
        val bounds = selected.objectBounds() ?: return null
        val crop = bounds
            .include(prompt = prompt, imageWidth = image.width, imageHeight = image.height)
            .expand(ratio = CropMarginRatio, imageWidth = image.width, imageHeight = image.height)
            .takeIf {
                options.isRefineEnabled &&
                        it.area <= image.width.toLong() * image.height * MaxCropAreaRatio
            }

        val refined = crop?.let {
            refine(
                image = image,
                crop = it,
                prompt = prompt,
                hintMask = selected.takeIf { options.isMaskHintEnabled },
                times = times,
            )
        }
        ensureActive()

        // 2차 분할을 했으면 자른 영역 안에서만 후처리해, 사진 전체를 훑지 않는다.
        val area = crop ?: PixelRect(left = 0, top = 0, right = image.width, bottom = image.height)
        val merged = refined ?: coarse
        val cleaned = times.measure(label = "후처리") {
            merged.postProcess(
                options = options,
                seeds = seeds.mapNotNull { it.relativeTo(rect = area) },
            )
        }
        val finalMask = cleaned.placeAt(rect = area, width = image.width, height = image.height)
        return times.toResult(
            source = if (crop == null) CutoutSource.Model else CutoutSource.ModelTwice,
            image = image,
            coarseMask = coarse,
            finalMask = finalMask,
            crop = crop,
            agreement = refined
                ?.placeAt(rect = area, width = image.width, height = image.height)
                ?.overlapWith(other = selected),
        )
    }

    override fun close() {
        // 진행 중인 추론이 끝난 뒤에 네이티브 자원을 해제한다.
        CoroutineScope(context = dispatcher).launch {
            fullSegmenter?.close()
            cropSegmenter?.close()
            fullSegmenter = null
            cropSegmenter = null
            analyzedImage = null
        }
    }

    /** @return [crop] 크기의 마스크 */
    private fun refine(
        image: Bitmap,
        crop: PixelRect,
        prompt: Prompt,
        hintMask: Mask?,
        times: MutableList<StageTime>,
    ): Mask {
        val segmenter = checkNotNull(value = cropSegmenter)
        val cropped = Bitmap.createBitmap(image, crop.left, crop.top, crop.width, crop.height)
        times.measure(label = "2차 분석") { segmenter.analyze(image = cropped) }

        // 자른 영역을 거의 채운 올가미는 배경까지 고르기 쉬우므로, 1차 결과가 있으면 점으로 바꾼다.
        val isLassoReplaced = hintMask != null && prompt is Prompt.Lasso
        val stroke = if (isLassoReplaced) null else prompt.toStrokeIn(crop = crop, image = image)
        // 탭과 칠하기는 1차에서 객체 일부를 놓칠 수 있어, 배경 힌트는 올가미에만 쓴다.
        val hints = hintMask
            ?.let { hintsFrom(mask = it, crop = crop, isBackgroundIncluded = isLassoReplaced) }
            .orEmpty()
            .map { it.toStroke() }
        return times.measure(label = "2차 분할") {
            segmenter.segment(image = cropped, strokes = hints + listOfNotNull(element = stroke))
        }
    }

    private fun hintsFrom(
        mask: Mask,
        crop: PixelRect,
        isBackgroundIncluded: Boolean,
    ): List<Hint> {
        val hints = (0 until HintGridSize * HintGridSize).mapNotNull { cell ->
            val x = (cell % HintGridSize + 0.5f) / HintGridSize
            val y = (cell / HintGridSize + 0.5f) / HintGridSize
            val pixelX = crop.left + (x * crop.width).toInt()
            val pixelY = crop.top + (y * crop.height).toInt()
            val confidence = mask.values[pixelY * mask.width + pixelX]
            val point = PromptPoint(x = x, y = y)
            when {
                confidence >= HintThreshold -> Hint(point = point, isPositive = true)
                isBackgroundIncluded && confidence <= BackgroundHintThreshold ->
                    Hint(point = point, isPositive = false)

                else -> null
            }
        }
        if (hints.any { it.isPositive }) return hints

        // 가늘거나 작은 객체는 칸 가운데에 걸리지 않을 수 있다.
        val best = mask.values.indices.maxBy { mask.values[it] }
        val point = PromptPoint(
            x = (best % mask.width + 0.5f - crop.left) / crop.width,
            y = (best / mask.width + 0.5f - crop.top) / crop.height,
        )
        return hints + Hint(point = point, isPositive = true)
    }

    private fun createSegmenter(): InteractiveSegmenter {
        val options = InteractiveSegmenterOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath(ModelAssetPath).build())
            .build()
        return InteractiveSegmenter.createFromOptions(context, options)
    }
}

private fun CutoutMethod.isModelUsed(kind: BackdropKind): Boolean = when (this) {
    CutoutMethod.Auto -> kind == BackdropKind.Complex
    CutoutMethod.Color -> false
    CutoutMethod.Model -> true
}

/** @return 마스크에 객체가 없으면 null */
private fun MutableList<StageTime>.toResult(
    source: CutoutSource,
    image: Bitmap,
    coarseMask: Mask,
    finalMask: Mask,
    crop: PixelRect?,
    agreement: Float?,
): CutoutResult? {
    val bounds = finalMask.objectBounds() ?: return null
    val cutout = measure(label = "이미지 생성") { image.cutOut(mask = finalMask, bounds = bounds) }
    return CutoutResult(
        source = source,
        coarseMask = coarseMask,
        finalMask = finalMask,
        bounds = bounds,
        crop = crop,
        agreement = agreement,
        cutout = cutout,
        times = this,
    )
}

/** 자른 영역의 네 변을 따라 배경인 위치를 고른다. */
private fun Mask.backdropPoints(crop: PixelRect): List<PixelPoint> =
    (0 until BackdropHintCount).flatMap { step ->
        val x = crop.left + (crop.width - 1) * step / (BackdropHintCount - 1)
        val y = crop.top + (crop.height - 1) * step / (BackdropHintCount - 1)
        listOf(
            PixelPoint(x = x, y = crop.top),
            PixelPoint(x = x, y = crop.bottom - 1),
            PixelPoint(x = crop.left, y = y),
            PixelPoint(x = crop.right - 1, y = y),
        )
    }.distinct().filter { values[it.y * width + it.x] < ObjectThreshold }

private fun PixelPoint.toHint(crop: PixelRect, isPositive: Boolean): Hint = Hint(
    point = PromptPoint(
        x = (x + 0.5f - crop.left) / crop.width,
        y = (y + 0.5f - crop.top) / crop.height,
    ),
    isPositive = isPositive,
)

/**
 * 사진 전체의 비율 좌표를 [crop] 안의 비율 좌표로 바꾸고, 밖으로 나간 점은 버린다.
 *
 * @return 남은 점이 없으면 null
 */
private fun Prompt.toStrokeIn(crop: PixelRect, image: Bitmap): Stroke? =
    densePoints(imageWidth = image.width, imageHeight = image.height)
        .map { point ->
            PromptPoint(
                x = (point.x * image.width - crop.left) / crop.width,
                y = (point.y * image.height - crop.top) / crop.height,
            )
        }
        .filter { it.x in 0f..1f && it.y in 0f..1f }
        .takeIf { it.isNotEmpty() }
        ?.let { toStroke(points = it) }

private fun Mask.postProcess(
    options: CutoutOptions,
    seeds: List<PixelPoint>,
): Mask {
    val selected = if (options.isPostProcessEnabled) keepSelected(seeds = seeds) else this
    return when {
        options.isHoleFillEnabled ->
            selected.fillHoles(maxAreaRatio = Float.POSITIVE_INFINITY)

        options.isPostProcessEnabled ->
            selected.fillHoles(maxAreaRatio = NoiseHoleAreaRatio)

        else -> selected
    }
}

/** [rect] 밖에 있으면 null. */
private fun PixelPoint.relativeTo(rect: PixelRect): PixelPoint? =
    if (x in rect.left until rect.right && y in rect.top until rect.bottom) {
        PixelPoint(x = x - rect.left, y = y - rect.top)
    } else {
        null
    }

private fun Prompt.toStroke(points: List<PromptPoint>): Stroke = strokeOf(
    brushMode = if (this is Prompt.Lasso) Stroke.BrushMode.LASSO else Stroke.BrushMode.POSITIVE,
    points = points,
)

private fun Hint.toStroke(): Stroke = strokeOf(
    brushMode = if (isPositive) Stroke.BrushMode.POSITIVE else Stroke.BrushMode.NEGATIVE,
    points = listOf(element = point),
)

private fun strokeOf(brushMode: Stroke.BrushMode, points: List<PromptPoint>): Stroke =
    Stroke.builder()
        .setBrushMode(brushMode)
        .setPoints(points.map { NormalizedKeypoint.create(it.x, it.y) })
        .setCompleted(true)
        .build()

private fun InteractiveSegmenter.analyze(image: Bitmap) {
    // 입력 MPImage를 close하면 원본 비트맵이 recycle되므로 닫지 않는다.
    setImage(BitmapImageBuilder(image).build())
}

private fun InteractiveSegmenter.segment(image: Bitmap, strokes: List<Stroke>): Mask =
    segment(strokes).use { output ->
        check(value = output.width == image.width && output.height == image.height) {
            "마스크와 이미지 크기가 다르다."
        }
        val values = FloatArray(size = image.width * image.height)
        ByteBufferExtractor.extract(output).asFloatBuffer().get(values)
        Mask(width = image.width, height = image.height, values = values)
    }

private fun Bitmap.cutOut(mask: Mask, bounds: PixelRect): Bitmap {
    val pixels = IntArray(size = bounds.width * bounds.height)
    getPixels(pixels, 0, bounds.width, bounds.left, bounds.top, bounds.width, bounds.height)
    for (y in 0 until bounds.height) {
        for (x in 0 until bounds.width) {
            val index = y * bounds.width + x
            val confidence = mask.values[(bounds.top + y) * mask.width + bounds.left + x]
            val alpha = ((pixels[index] ushr 24) * opacityOf(confidence = confidence)).roundToInt()
            pixels[index] = (pixels[index] and 0x00FFFFFF) or (alpha shl 24)
        }
    }
    return Bitmap.createBitmap(pixels, bounds.width, bounds.height, Bitmap.Config.ARGB_8888)
}

private inline fun <T> MutableList<StageTime>.measure(label: String, block: () -> T): T {
    val (value, duration) = measureTimedValue(block = block)
    add(element = StageTime(label = label, duration = duration))
    return value
}
