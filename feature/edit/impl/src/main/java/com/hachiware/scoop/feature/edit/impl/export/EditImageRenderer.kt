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
import android.util.Log
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withSave
import androidx.core.net.toUri
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.domain.edit.model.ExportSize
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.feature.edit.impl.canvas.fittedPhotoSize
import com.hachiware.scoop.feature.edit.impl.sticker.loadFileSticker
import com.hachiware.scoop.feature.edit.impl.sticker.loadRemoteSticker
import com.hachiware.scoop.feature.edit.impl.sticker.stickerDrawableRes
import com.hachiware.scoop.feature.edit.impl.sticker.stickerFilePath
import com.hachiware.scoop.feature.edit.impl.sticker.stickerUrl
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.max
import kotlin.math.roundToInt

/** 그라데이션 색과 자리별 밝기는 평균만 필요하므로 이 크기의 정사각형으로 줄여 읽는다. */
private const val ColorSampleSide = 64

/** 크게 확대한 고해상도 사진에서 메모리가 부족하지 않도록 긴 변을 이 크기까지만 읽는다. */
private const val MaxPhotoSide = 4096f

/** 선택 테두리·도구와 원본 파일의 메타정보가 남지 않도록, 화면을 캡처하지 않고 사진과 스티커를 다시 그린다. */
// TODO: 원본 사진 디코딩은 데이터 레이어의 역할이지만, 이를 쓰는 합성이 이 모듈의 스티커 키 해석과 파일 스티커 로딩에 의존해 여기에 둔다.
//  ViewModel 테스트가 필요하면 인터페이스로 분리해 가짜 구현으로 바꿀 수 있게 한다.
internal class EditImageRenderer @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun render(export: EditExport): Bitmap =
        withContext(context = Dispatchers.IO) {
            val size = ExportSize.Story
            val photo = decodePhoto(export = export, size = size)
            // 화면이 색을 다 읽기 전에 저장해도 결과물이 달라지지 않도록 직접 읽는다.
            val background = export.background ?: loadGradientOrNull(imageUri = export.imageUri)
            val result = createBitmap(width = size.width, height = size.height)
            val canvas = Canvas(result)
            canvas.drawBackground(gradient = background, size = size)
            canvas.drawPhoto(photo = photo, transform = export.photoTransform, size = size)
            export.stickers.forEach { sticker ->
                canvas.drawSticker(
                    sticker = sticker,
                    size = size
                )
            }
            result
        }

    suspend fun loadPhotoColors(imageUri: String): PhotoColors =
        withContext(context = Dispatchers.IO) {
            val source = ImageDecoder.createSource(context.contentResolver, imageUri.toUri())
            val sample = ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
                decoder.setTargetSize(ColorSampleSide, ColorSampleSide)
            }
            PhotoColors(gradient = sample.toPhotoGradient(), luminance = sample.toImageLuminance())
        }

    /** 배경색을 읽지 못해도 사진과 스티커는 저장할 수 있게 한다. */
    private suspend fun loadGradientOrNull(imageUri: String): PhotoGradient? =
        try {
            loadPhotoColors(imageUri = imageUri).gradient
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.w("EditImageRenderer", "사진의 색을 읽지 못해 기본 배경색을 쓴다.", exception)
            null
        }

    private fun decodePhoto(export: EditExport, size: ExportSize): Bitmap {
        val source = ImageDecoder.createSource(context.contentResolver, export.imageUri.toUri())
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
            val scale = minOf(
                a = fitted.width * export.photoTransform.scale / width,
                b = MaxPhotoSide / max(a = width, b = height),
            )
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

    /** 화면의 [com.hachiware.scoop.feature.edit.impl.canvas.EditPhoto]와 같은 배치 규칙을 유지해야 한다. */
    private fun Canvas.drawPhoto(photo: Bitmap, transform: StickerTransform, size: ExportSize) {
        val fitted = fittedPhotoSize(
            aspectRatio = photo.width.toFloat() / photo.height,
            canvasWidth = size.width.toFloat(),
            canvasHeight = size.height.toFloat(),
        )
        val halfWidth = fitted.width * transform.scale / 2f
        val halfHeight = fitted.height * transform.scale / 2f

        withSave {
            translate(transform.centerX * size.width, transform.centerY * size.height)
            rotate(transform.rotationDegrees)
            val bounds = RectF(-halfWidth, -halfHeight, halfWidth, halfHeight)
            // 돌린 사진의 가장자리가 계단처럼 보이지 않게 한다.
            drawBitmap(
                photo,
                null,
                bounds,
                Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
            )
        }
    }

    /** [drawSticker]와 같은 규칙으로, 긴 변이 스티커 크기가 되게 놓는다. */
    private fun Canvas.drawBitmapSticker(
        bitmap: Bitmap,
        transform: StickerTransform,
        size: ExportSize,
    ) {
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
            val bitmap = checkNotNull(value = loadFileSticker(path = path)) {
                "스티커 파일이 없다: $path"
            }
            drawBitmapSticker(bitmap = bitmap, transform = sticker.transform, size = size)
            return
        }
        val url = stickerUrl(stickerKey = sticker.stickerKey)
        if (url != null) {
            // 스티커가 빠진 결과물을 성공으로 알리지 않는다.
            val bitmap = checkNotNull(value = loadRemoteSticker(url = url)) {
                "스티커 이미지를 읽지 못했다: $url"
            }
            drawBitmapSticker(bitmap = bitmap, transform = sticker.transform, size = size)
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
