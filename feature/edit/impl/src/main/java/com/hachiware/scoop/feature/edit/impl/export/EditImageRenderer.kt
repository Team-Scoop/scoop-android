package com.hachiware.scoop.feature.edit.impl.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorSpace
import android.graphics.ImageDecoder
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withSave
import androidx.core.net.toUri
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.domain.edit.model.ExportSize
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.feature.edit.impl.component.fittedPhotoSize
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
// TODO: 원본 사진 디코딩은 데이터 레이어의 역할이지만, 이를 쓰는 합성이 이 모듈의 스티커 키 해석과 파일 스티커 로딩에 의존해 여기에 둔다.
//  ViewModel 테스트가 필요하면 인터페이스로 분리해 가짜 구현으로 바꿀 수 있게 한다.
internal class EditImageRenderer @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun render(export: EditExport): Bitmap =
        withContext(context = Dispatchers.IO) {
            val size = ExportSize.Story
            val photo = decodePhoto(imageUri = export.imageUri, size = size)
            val result = createBitmap(width = size.width, height = size.height)
            val canvas = Canvas(result)
            canvas.drawBackground(gradient = export.background, size = size)
            canvas.drawPhoto(photo = photo, size = size)
            export.stickers.forEach { sticker -> canvas.drawSticker(sticker = sticker, size = size) }
            result
        }

    suspend fun loadGradient(imageUri: String): PhotoGradient =
        withContext(context = Dispatchers.IO) {
            val source = ImageDecoder.createSource(context.contentResolver, imageUri.toUri())
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
                decoder.setTargetSize(GradientSampleSide, GradientSampleSide)
            }.toPhotoGradient()
        }

    private fun decodePhoto(imageUri: String, size: ExportSize): Bitmap {
        val source = ImageDecoder.createSource(context.contentResolver, imageUri.toUri())
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val width = info.size.width
            val height = info.size.height
            // 그림을 소프트웨어 캔버스에 그리므로 하드웨어 비트맵은 쓸 수 없다.
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
            val fitted = fittedPhotoSize(
                aspectRatio = width.toFloat() / height,
                canvasWidth = size.width.toFloat(),
                canvasHeight = size.height.toFloat(),
            )
            val scale = fitted.width / width
            if (scale < 1f) {
                decoder.setTargetSize(
                    (width * scale).roundToInt().coerceAtLeast(minimumValue = 1),
                    (height * scale).roundToInt().coerceAtLeast(minimumValue = 1),
                )
            }
        }
    }

    private fun Canvas.drawBackground(gradient: PhotoGradient?, size: ExportSize) {
        if (gradient == null) {
            drawColor(ScoopColors.bgBase.toArgb())
            return
        }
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
        drawRect(0f, 0f, size.width.toFloat(), size.height.toFloat(), paint)
    }

    /** 화면처럼 사진 전체가 보이도록 가운데에 놓는다. */
    private fun Canvas.drawPhoto(photo: Bitmap, size: ExportSize) {
        val fitted = fittedPhotoSize(
            aspectRatio = photo.width.toFloat() / photo.height,
            canvasWidth = size.width.toFloat(),
            canvasHeight = size.height.toFloat(),
        )
        val left = (size.width - fitted.width) / 2f
        val top = (size.height - fitted.height) / 2f
        val bounds = RectF(left, top, left + fitted.width, top + fitted.height)
        drawBitmap(photo, null, bounds, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    /** [drawSticker]와 같은 규칙으로, 긴 변이 스티커 크기가 되게 놓는다. */
    private fun Canvas.drawFileSticker(
        path: String,
        transform: StickerTransform,
        size: ExportSize
    ) {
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
            drawable.setBounds(0, 0, width.roundToInt(), height.roundToInt())
            drawable.draw(this)
        }
    }
}
