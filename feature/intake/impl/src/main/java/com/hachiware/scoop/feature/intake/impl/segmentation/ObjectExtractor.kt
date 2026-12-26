package com.hachiware.scoop.feature.intake.impl.segmentation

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
import com.hachiware.scoop.feature.intake.impl.contract.Cutout
import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import com.hachiware.scoop.feature.intake.impl.contract.Prompt
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val ModelAssetPath = "interactive_segmentation.task"
private const val MaxImageSide = 2048

private const val CropMarginRatio = 0.1f

// 자른 영역이 사진의 이 비율보다 넓으면 확대 효과가 작으므로 2차 분할을 건너뛴다.
private const val MaxCropAreaRatio = 0.6f

// 1차 마스크를 이 개수의 칸으로 나눠, 칸 가운데가 확실한 객체나 배경이면 2차 분할의 힌트로 쓴다.
private const val HintGridSize = 6
private const val HintThreshold = 0.9f
private const val BackgroundHintThreshold = 0.05f

// 색으로 찾은 객체를 다듬을 때 자르는 여백과, 객체와 배경을 가리키는 점의 개수.
private const val ColorCropMarginRatio = 0.12f
private const val ColorHintGridSize = 8
private const val BackdropHintCount = 5

// 테두리는 객체 영역의 긴 변을 이 개수 이하의 칸으로 나눠 구한다.
private const val OutlineGridSize = 512

/** [prompt]는 객체를 찾는 데 쓴 입력, [contours]는 객체 조각마다의 테두리다. */
internal class ExtractedObject(
    val prompt: Prompt,
    val cutout: Cutout,
    val contours: List<List<ImagePoint>>,
)

/** 2차 분할에서 객체나 배경의 위치를 모델에 알려 주는 점. */
private class Hint(val point: ImagePoint, val isPositive: Boolean)

/**
 * 가리킨 객체를 찾아 잘라 낸다.
 *
 * 배경이 투명하거나 단색·그라데이션이면 배경을 지워서, 아니면 모델로 찾은 뒤 그 영역을 확대해 다듬는다.
 */
internal class ObjectExtractor @Inject constructor(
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

    /** 객체를 고르기 전에 끝낼 수 있는 일을 미리 한다. */
    suspend fun prepare(image: Bitmap) {
        withContext(context = dispatcher) {
            val backdrop = backdropOf(image = image)
            ensureActive()
            if (backdrop.kind == BackdropKind.Complex) {
                analyzedSegmenter(image = image)
            } else {
                piecesOf(backdrop = backdrop)
            }
            ensureActive()
            if (backdrop.kind != BackdropKind.Transparent) refiningSegmenter()
        }
    }

    /**
     * [prepare]에서 끝내지 않은 일이 있으면 이때 한다.
     *
     * 지그재그로 칠하다 일찍 손을 떼면 올가미로 보일 수 있어, 올가미로 찾지 못하면 칠하기로 다시 찾는다.
     *
     * @return 객체를 찾지 못하면 null
     */
    suspend fun extract(image: Bitmap, prompt: Prompt): ExtractedObject? =
        withContext(context = dispatcher) {
            extractOnce(image = image, prompt = prompt) ?: (prompt as? Prompt.Lasso)?.let {
                extractOnce(image = image, prompt = Prompt.Paint(points = it.points))
            }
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

    private fun CoroutineScope.extractOnce(image: Bitmap, prompt: Prompt): ExtractedObject? {
        val backdrop = backdropOf(image = image)
        val mask = if (backdrop.kind == BackdropKind.Complex) {
            findWithModel(image = image, prompt = prompt)
        } else {
            findFromBackdrop(image = image, backdrop = backdrop, prompt = prompt)
        }
        ensureActive()
        return mask?.let { cutOut(image = image, mask = it, prompt = prompt) }
    }

    private fun backdropOf(image: Bitmap): Backdrop {
        backdrop?.takeIf { backdropImage === image }?.let { return it }
        pieces = null
        val pixels = IntArray(size = image.width * image.height)
        image.getPixels(pixels, 0, image.width, 0, 0, image.width, image.height)
        return analyzeBackdrop(pixels = pixels, width = image.width, height = image.height).also {
            backdropImage = image
            backdrop = it
        }
    }

    private fun piecesOf(backdrop: Backdrop): Pieces =
        pieces ?: backdrop.objects.toPieces().also { pieces = it }

    /** 사진 전체의 분석을 마친 태스크. */
    private fun analyzedSegmenter(image: Bitmap): InteractiveSegmenter {
        val segmenter = fullSegmenter ?: createSegmenter().also { fullSegmenter = it }
        if (analyzedImage !== image) {
            segmenter.analyze(image = image)
            analyzedImage = image
        }
        return segmenter
    }

    private fun refiningSegmenter(): InteractiveSegmenter =
        cropSegmenter ?: createSegmenter().also { cropSegmenter = it }

    /** 배경을 뺀 조각 중 가리킨 것을 고르고, 한 물체이면 모델로 경계를 다듬는다. */
    private fun CoroutineScope.findFromBackdrop(
        image: Bitmap,
        backdrop: Backdrop,
        prompt: Prompt,
    ): Mask? {
        val pieces = piecesOf(backdrop = backdrop)
        ensureActive()
        val labels = pieces.select(prompt = prompt)
        if (labels.isEmpty()) return null
        val selected = pieces.toMask(selected = labels)
        if (backdrop.kind == BackdropKind.Transparent || !pieces.isSingleObject(selected = labels)) {
            return selected
        }

        val crop = selected.objectBounds()?.expand(
            ratio = ColorCropMarginRatio,
            imageWidth = image.width,
            imageHeight = image.height,
        ) ?: return null
        val refined = refineFromColor(image = image, crop = crop, selected = selected)
        // 흰 배경의 흰 접시처럼 색으로 놓친 부분이 크면 영역 끝에서 잘리므로 한 번만 넓혀 다시 한다.
        val widerCrop = refined.objectBounds()
            ?.takeIf {
                it.isClippedBy(rect = crop, imageWidth = image.width, imageHeight = image.height)
            }
            ?.expand(
                ratio = ColorCropMarginRatio,
                imageWidth = image.width,
                imageHeight = image.height,
            )
            ?: return refined
        ensureActive()
        return refineFromColor(image = image, crop = widerCrop, selected = selected)
    }

    /** @return 사진 크기의 마스크 */
    private fun refineFromColor(image: Bitmap, crop: PixelRect, selected: Mask): Mask {
        val inner = selected.innerPoints(rect = crop, gridSize = ColorHintGridSize)
        val hints = inner.map { it.toHint(crop = crop, isPositive = true) } +
                selected.backdropPoints(crop = crop)
                    .map { it.toHint(crop = crop, isPositive = false) }
        return segmentCrop(image = image, crop = crop, strokes = hints.map { it.toStroke() })
            .keepSelected(seeds = inner.mapNotNull { it.relativeTo(rect = crop) })
            .fillHoles()
            .placeAt(rect = crop, width = image.width, height = image.height)
    }

    /** 사진 전체에서 모델로 찾고, 찾은 영역을 확대해 한 번 더 찾는다. */
    private fun CoroutineScope.findWithModel(image: Bitmap, prompt: Prompt): Mask? {
        val seeds = prompt.seeds(imageWidth = image.width, imageHeight = image.height)
        val stroke = prompt.toStroke(
            points = prompt.densePoints(imageWidth = image.width, imageHeight = image.height),
        )
        val coarse = analyzedSegmenter(image = image)
            .segment(image = image, strokes = listOf(element = stroke))
            .keepSelected(seeds = seeds)
        ensureActive()

        val crop = (coarse.objectBounds() ?: return null)
            .include(prompt = prompt, imageWidth = image.width, imageHeight = image.height)
            .expand(ratio = CropMarginRatio, imageWidth = image.width, imageHeight = image.height)
        if (crop.area > image.width.toLong() * image.height * MaxCropAreaRatio) {
            return coarse.fillHoles()
        }

        // 자른 영역을 거의 채운 올가미는 배경까지 고르기 쉬우므로 점으로 바꾼다.
        // 탭과 칠하기는 1차에서 객체 일부를 놓칠 수 있어, 배경 힌트는 올가미에만 쓴다.
        val isLasso = prompt is Prompt.Lasso
        val hints = hintsFrom(mask = coarse, crop = crop, isBackgroundIncluded = isLasso)
        val cropStroke = if (isLasso) null else prompt.toStrokeIn(crop = crop, image = image)
        return segmentCrop(
            image = image,
            crop = crop,
            strokes = hints.map { it.toStroke() } + listOfNotNull(element = cropStroke),
        )
            .keepSelected(seeds = seeds.mapNotNull { it.relativeTo(rect = crop) })
            .fillHoles()
            .placeAt(rect = crop, width = image.width, height = image.height)
    }

    /** @return [crop] 크기의 마스크 */
    private fun segmentCrop(image: Bitmap, crop: PixelRect, strokes: List<Stroke>): Mask {
        val segmenter = refiningSegmenter()
        val cropped = Bitmap.createBitmap(image, crop.left, crop.top, crop.width, crop.height)
        segmenter.analyze(image = cropped)
        return segmenter.segment(image = cropped, strokes = strokes)
    }

    private fun createSegmenter(): InteractiveSegmenter {
        val options = InteractiveSegmenterOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath(ModelAssetPath).build())
            .build()
        return InteractiveSegmenter.createFromOptions(context, options)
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
        val point = ImagePoint(x = x, y = y)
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
    val point = ImagePoint(
        x = (best % mask.width + 0.5f - crop.left) / crop.width,
        y = (best / mask.width + 0.5f - crop.top) / crop.height,
    )
    return hints + Hint(point = point, isPositive = true)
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
    point = ImagePoint(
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
            ImagePoint(
                x = (point.x * image.width - crop.left) / crop.width,
                y = (point.y * image.height - crop.top) / crop.height,
            )
        }
        .filter { it.x in 0f..1f && it.y in 0f..1f }
        .takeIf { it.isNotEmpty() }
        ?.let { toStroke(points = it) }

/** [rect] 밖에 있으면 null. */
private fun PixelPoint.relativeTo(rect: PixelRect): PixelPoint? =
    if (x in rect.left until rect.right && y in rect.top until rect.bottom) {
        PixelPoint(x = x - rect.left, y = y - rect.top)
    } else {
        null
    }

private fun Prompt.toStroke(points: List<ImagePoint>): Stroke = strokeOf(
    brushMode = if (this is Prompt.Lasso) Stroke.BrushMode.LASSO else Stroke.BrushMode.POSITIVE,
    points = points,
)

private fun Hint.toStroke(): Stroke = strokeOf(
    brushMode = if (isPositive) Stroke.BrushMode.POSITIVE else Stroke.BrushMode.NEGATIVE,
    points = listOf(element = point),
)

private fun strokeOf(brushMode: Stroke.BrushMode, points: List<ImagePoint>): Stroke =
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

/** @return 마스크에 객체가 없으면 null */
private fun cutOut(image: Bitmap, mask: Mask, prompt: Prompt): ExtractedObject? {
    val bounds = mask.objectBounds() ?: return null
    val width = image.width
    val height = image.height
    val left = bounds.left
    val top = bounds.top
    val cropWidth = bounds.width
    val cropHeight = bounds.height
    val pixels = IntArray(size = cropWidth * cropHeight)
    image.getPixels(pixels, 0, cropWidth, left, top, cropWidth, cropHeight)
    for (y in 0 until cropHeight) {
        for (x in 0 until cropWidth) {
            val index = y * cropWidth + x
            val opacity = opacityOf(confidence = mask.values[(top + y) * width + left + x])
            val alpha = ((pixels[index] ushr 24) * opacity).roundToInt()
            pixels[index] = (pixels[index] and 0x00FFFFFF) or (alpha shl 24)
        }
    }
    val step = ceil(x = max(a = cropWidth, b = cropHeight).toFloat() / OutlineGridSize).toInt()
    val contours = traceContours(
        columns = (cropWidth + step - 1) / step,
        rows = (cropHeight + step - 1) / step,
    ) { x, y ->
        val pixelX = left + min(a = x * step + step / 2, b = cropWidth - 1)
        val pixelY = top + min(a = y * step + step / 2, b = cropHeight - 1)
        mask.values[pixelY * width + pixelX] >= ObjectThreshold
    }
    return ExtractedObject(
        prompt = prompt,
        cutout = Cutout(
            id = UUID.randomUUID().toString(),
            bitmap = Bitmap.createBitmap(pixels, cropWidth, cropHeight, Bitmap.Config.ARGB_8888),
            left = left,
            top = top,
        ),
        contours = contours.map { contour ->
            contour.map { point ->
                ImagePoint(
                    x = (left + min(a = point.x * step, b = cropWidth.toFloat())) / width,
                    y = (top + min(a = point.y * step, b = cropHeight.toFloat())) / height,
                )
            }
        },
    )
}
