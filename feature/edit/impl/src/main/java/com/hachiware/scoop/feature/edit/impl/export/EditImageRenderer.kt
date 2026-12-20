package com.hachiware.scoop.feature.edit.impl.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorSpace
import android.graphics.ImageDecoder
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.VectorDrawable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import androidx.core.graphics.withSave
import androidx.core.graphics.withTranslation
import androidx.core.net.toUri
import com.hachiware.scoop.domain.edit.model.ExportSize
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.feature.edit.impl.component.loadFileSticker
import com.hachiware.scoop.feature.edit.impl.component.stickerDrawableRes
import com.hachiware.scoop.feature.edit.impl.component.stickerFilePath
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.roundToInt

/** 그라데이션 색은 평균만 필요하므로 이 크기의 정사각형으로 줄여 읽는다. */
private const val GradientSampleSide = 64

/** 선택 테두리·도구와 원본 파일의 메타정보가 남지 않도록, 화면을 캡처하지 않고 사진과 스티커를 다시 그린다. */
// TODO: 원본 사진 디코딩은 데이터 레이어의 역할이지만, 스티커 에셋과 벡터 렌더링이 이 모듈에 있어 여기에 둔다.
//  스티커 에셋을 :core:resource로 옮기면 합성과 저장을 데이터 레이어로 내리는 것을 고려한다.
//  그전까지 ViewModel 테스트가 필요하면 인터페이스로 분리해 가짜 구현으로 바꿀 수 있게 한다.
internal class EditImageRenderer @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun render(imageUri: String, stickers: List<PlacedSticker>): Bitmap =
        withContext(context = Dispatchers.IO) {
            val (photo, size) = decodePhoto(imageUri = imageUri, sizeFor = ExportSize::of)
            val result = createBitmap(width = size.width, height = size.height)
            val canvas = Canvas(result)
            canvas.drawColor(Color.WHITE)
            canvas.drawPhoto(photo = photo, size = size)
            stickers.forEach { sticker -> canvas.drawSticker(sticker = sticker, size = size) }
            result
        }

    /** [render]와 달리 스티커는 편집 화면처럼 사진 밖으로 나간 부분도 배경 위에 그린다. */
    suspend fun renderStory(imageUri: String, stickers: List<PlacedSticker>): Bitmap =
        withContext(context = Dispatchers.IO) {
            val gradient = decodeGradient(imageUri = imageUri)
            val story = ExportSize.Story
            val (photo, size) = decodePhoto(imageUri = imageUri) { width, height ->
                ExportSize.of(canvasWidth = width, canvasHeight = height).fitInside(bounds = story)
            }
            val result = createBitmap(width = story.width, height = story.height)
            val canvas = Canvas(result)
            canvas.drawGradient(gradient = gradient, size = story)
            canvas.withTranslation(
                x = (story.width - size.width) / 2f,
                y = (story.height - size.height) / 2f,
            ) {
                withClip(left = 0, top = 0, right = size.width, bottom = size.height) {
                    drawColor(Color.WHITE)
                    drawPhoto(photo = photo, size = size)
                }
                stickers.forEach { sticker -> drawSticker(sticker = sticker, size = size) }
            }
            result
        }

    suspend fun loadGradient(imageUri: String): PhotoGradient =
        withContext(context = Dispatchers.IO) { decodeGradient(imageUri = imageUri) }

    private fun decodeGradient(imageUri: String): PhotoGradient {
        val source = ImageDecoder.createSource(context.contentResolver, imageUri.toUri())
        return ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
            decoder.setTargetSize(GradientSampleSide, GradientSampleSide)
        }.toPhotoGradient()
    }

    private fun decodePhoto(
        imageUri: String,
        sizeFor: (width: Int, height: Int) -> ExportSize,
    ): Pair<Bitmap, ExportSize> {
        val source = ImageDecoder.createSource(context.contentResolver, imageUri.toUri())
        var exportSize: ExportSize? = null
        val photo = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val width = info.size.width
            val height = info.size.height
            val size = sizeFor(width, height)
            exportSize = size
            // 그림을 소프트웨어 캔버스에 그리므로 하드웨어 비트맵은 쓸 수 없다.
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
            val scale = max(a = size.width.toFloat() / width, b = size.height.toFloat() / height)
            if (scale < 1f) {
                decoder.setTargetSize(
                    (width * scale).roundToInt().coerceAtLeast(minimumValue = 1),
                    (height * scale).roundToInt().coerceAtLeast(minimumValue = 1),
                )
            }
        }
        return photo to checkNotNull(value = exportSize)
    }

    private fun Canvas.drawGradient(gradient: PhotoGradient, size: ExportSize) {
        // 어두운 색의 완만한 그라데이션은 띠가 보이기 쉬워 디더링한다.
        val paint = Paint(Paint.DITHER_FLAG)
        paint.shader = LinearGradient(
            0f,
            0f,
            0f,
            size.height.toFloat(),
            gradient.top,
            gradient.bottom,
            Shader.TileMode.CLAMP,
        )
        drawPaint(paint)
    }

    private fun Canvas.drawPhoto(photo: Bitmap, size: ExportSize) {
        val scale =
            max(a = size.width.toFloat() / photo.width, b = size.height.toFloat() / photo.height)
        val width = photo.width * scale
        val height = photo.height * scale
        val left = (size.width - width) / 2f
        val top = (size.height - height) / 2f
        drawBitmap(
            photo,
            null,
            RectF(left, top, left + width, top + height),
            Paint(Paint.FILTER_BITMAP_FLAG)
        )
    }

    /** [drawSticker]와 같은 규칙으로, 긴 변이 스티커 크기가 되게 놓는다. */
    private fun Canvas.drawFileSticker(path: String, transform: StickerTransform, size: ExportSize) {
        val bitmap = checkNotNull(value = loadFileSticker(path = path)) { "스티커 파일이 없다: $path" }
        val fit = transform.scale * size.width / max(a = bitmap.width, b = bitmap.height)
        val width = bitmap.width * fit
        val height = bitmap.height * fit

        withSave {
            translate(transform.centerX * size.width, transform.centerY * size.height)
            rotate(transform.rotationDegrees)
            val bounds = RectF(-width / 2f, -height / 2f, width / 2f, height / 2f)
            drawBitmap(bitmap, null, bounds, Paint(Paint.FILTER_BITMAP_FLAG))
        }
    }

    /** 화면의 스티커 레이어와 같은 배치 규칙을 유지해야 한다. */
    private fun Canvas.drawSticker(sticker: PlacedSticker, size: ExportSize) {
        val path = stickerFilePath(stickerKey = sticker.stickerKey)
        if (path != null) {
            drawFileSticker(path = path, transform = sticker.transform, size = size)
            return
        }
        val drawableRes = stickerDrawableRes(stickerKey = sticker.stickerKey)
        val drawable = checkNotNull(value = context.getDrawable(drawableRes))
        val transform = sticker.transform
        val fit = transform.scale * size.width / max(
            a = drawable.intrinsicWidth,
            b = drawable.intrinsicHeight
        )
        val width = drawable.intrinsicWidth * fit
        val height = drawable.intrinsicHeight * fit

        withSave {
            translate(transform.centerX * size.width, transform.centerY * size.height)
            rotate(transform.rotationDegrees)
            translate(-width / 2f, -height / 2f)
            if (drawable is VectorDrawable) {
                val vector =
                    ImageVector.vectorResource(res = context.resources, resId = drawableRes)
                drawImageVector(vector = vector, width = width, height = height)
            } else {
                drawable.setBounds(0, 0, width.roundToInt(), height.roundToInt())
                drawable.draw(this)
            }
        }
    }
}
