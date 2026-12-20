package com.hachiware.scoop.feature.intake.impl.segmentation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ColorSpace
import android.graphics.ImageDecoder
import androidx.core.net.toUri
import com.hachiware.scoop.feature.intake.impl.contract.Cutout
import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.ByteBufferExtractor
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.components.containers.NormalizedKeypoint
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.interactivesegmenter.InteractiveSegmenter
import com.google.mediapipe.tasks.vision.interactivesegmenter.InteractiveSegmenterOptions
import com.google.mediapipe.tasks.vision.interactivesegmenter.Stroke
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val ModelAssetPath = "interactive_segmentation.task"
private const val MaxImageSide = 2048
private const val ObjectThreshold = 0.5f

// 경계가 계단처럼 보이지 않도록 이 구간의 확신도는 반투명하게 남긴다.
private const val EdgeStart = 0.4f
private const val EdgeEnd = 0.6f

// 올가미 선을 이 간격(이미지 픽셀) 이하의 점으로 나눠 모델에 넘긴다.
private const val LassoPointSpacing = 8f

// 테두리는 객체 영역의 긴 변을 이 개수 이하의 칸으로 나눠 구한다.
private const val OutlineGridSize = 512

/** 배경을 지운 객체 [cutout]과, 원본 사진에서 객체 조각마다를 두르는 테두리 [contours]. */
internal class ExtractedObject(
    val cutout: Cutout,
    val contours: List<List<ImagePoint>>,
)

/** 사진을 읽고, 올가미로 두른 객체를 MediaPipe Interactive Segmenter로 잘라낸다. */
internal class ObjectExtractor @Inject constructor(
    @ApplicationContext private val context: Context,
) : AutoCloseable {
    // 태스크는 setImage 상태를 가지며 동시 호출을 보장하지 않으므로 한 번에 하나씩 실행한다.
    private val dispatcher = Dispatchers.Default.limitedParallelism(parallelism = 1)
    private var segmenter: InteractiveSegmenter? = null
    private var segmentedImage: Bitmap? = null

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

    /**
     * [lasso]로 두른 객체를 배경이 투명한 비트맵으로 잘라낸다.
     *
     * @param lasso 그린 순서대로 잇고, 끝점에서 시작점까지 직선으로 닫은 영역
     * @return 객체를 찾지 못하면 null
     */
    suspend fun extract(image: Bitmap, lasso: List<ImagePoint>): ExtractedObject? =
        withContext(context = dispatcher) {
            val segmenter = segmenter ?: createSegmenter().also { segmenter = it }
            if (segmentedImage !== image) {
                // 입력 MPImage를 close하면 원본 비트맵이 recycle되므로 닫지 않는다.
                segmenter.setImage(BitmapImageBuilder(image).build())
                segmentedImage = image
            }
            val stroke = Stroke.builder()
                .setBrushMode(Stroke.BrushMode.LASSO)
                .setPoints(closedOutline(image = image, points = lasso))
                .setCompleted(true)
                .build()
            segmenter.segment(listOf(element = stroke)).use { mask ->
                cutOut(image = image, mask = mask)
            }
        }

    override fun close() {
        // 진행 중인 추론이 끝난 뒤에 네이티브 자원을 해제한다.
        CoroutineScope(context = dispatcher).launch {
            segmenter?.close()
            segmenter = null
            segmentedImage = null
        }
    }

    /** 끝점과 시작점을 잇는 직선까지 포함해, 선 위에 촘촘히 점을 놓는다. */
    private fun closedOutline(image: Bitmap, points: List<ImagePoint>): List<NormalizedKeypoint> =
        points.indices.flatMap { index ->
            val from = points[index]
            val to = points[(index + 1) % points.size]
            val length = hypot(
                x = (to.x - from.x) * image.width,
                y = (to.y - from.y) * image.height,
            )
            val steps = ceil(x = length / LassoPointSpacing).toInt().coerceAtLeast(minimumValue = 1)
            List(size = steps) { step ->
                val fraction = step.toFloat() / steps
                NormalizedKeypoint.create(
                    from.x + (to.x - from.x) * fraction,
                    from.y + (to.y - from.y) * fraction,
                )
            }
        }

    private fun createSegmenter(): InteractiveSegmenter {
        val options = InteractiveSegmenterOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath(ModelAssetPath).build())
            .build()
        return InteractiveSegmenter.createFromOptions(context, options)
    }
}

/** 마스크의 확신도를 알파로 옮기고 객체를 감싸는 영역만 남긴다. */
private fun cutOut(image: Bitmap, mask: MPImage): ExtractedObject? {
    val width = image.width
    val height = image.height
    check(value = mask.width == width && mask.height == height) { "마스크와 이미지 크기가 다르다." }
    val confidence = ByteBufferExtractor.extract(mask).asFloatBuffer()

    var left = width
    var top = height
    var right = -1
    var bottom = -1
    for (y in 0 until height) {
        for (x in 0 until width) {
            if (confidence.get(y * width + x) < ObjectThreshold) continue
            if (x < left) left = x
            if (x > right) right = x
            if (y < top) top = y
            if (y > bottom) bottom = y
        }
    }
    if (right < 0) return null

    val cropWidth = right - left + 1
    val cropHeight = bottom - top + 1
    val pixels = IntArray(size = cropWidth * cropHeight)
    image.getPixels(pixels, 0, cropWidth, left, top, cropWidth, cropHeight)
    for (y in 0 until cropHeight) {
        for (x in 0 until cropWidth) {
            val index = y * cropWidth + x
            val opacity = ((confidence.get((top + y) * width + left + x) - EdgeStart) /
                (EdgeEnd - EdgeStart)).coerceIn(minimumValue = 0f, maximumValue = 1f)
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
        confidence.get(pixelY * width + pixelX) >= ObjectThreshold
    }
    return ExtractedObject(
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
