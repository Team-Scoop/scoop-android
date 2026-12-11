package com.hachiware.scoop.feature.edit.impl.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorSpace
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.VectorDrawable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withSave
import androidx.core.net.toUri
import com.hachiware.scoop.domain.edit.model.ExportSize
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.feature.edit.impl.component.stickerDrawableRes
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * 편집 문서를 저장 규격의 sRGB 비트맵으로 합성한다. 화면을 캡처하지 않고 사진과 스티커만 다시 그리므로
 * 선택 테두리·핸들·도구는 들어가지 않고, 원본 파일의 메타정보도 남지 않는다.
 */
// TODO: 원본 사진 디코딩은 데이터 레이어의 역할이지만, 스티커 에셋과 벡터 렌더링이 이 모듈에 있어 여기에 둔다.
//  스티커 에셋을 :core:resource로 옮기면 합성과 저장을 데이터 레이어로 내리는 것을 고려한다.
//  그전까지 ViewModel 테스트가 필요하면 인터페이스로 분리해 가짜 구현으로 바꿀 수 있게 한다.
internal class EditImageRenderer @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    /**
     * [imageUri] 사진 위에 [stickers]를 순서대로 그린다. 투명한 곳은 흰색이 된다.
     * 사진을 읽지 못하면 예외를 던진다.
     */
    suspend fun render(imageUri: String, stickers: List<PlacedSticker>): Bitmap =
        withContext(context = Dispatchers.IO) {
            val (photo, size) = decodePhoto(imageUri = imageUri)
            val result = createBitmap(width = size.width, height = size.height)
            val canvas = Canvas(result)
            canvas.drawColor(Color.WHITE)
            canvas.drawPhoto(photo = photo, size = size)
            stickers.forEach { sticker -> canvas.drawSticker(sticker = sticker, size = size) }
            result
        }

    /** EXIF 방향을 적용해 디코딩한다. 출력보다 큰 사진은 출력 크기를 덮는 만큼만 읽는다. */
    private fun decodePhoto(imageUri: String): Pair<Bitmap, ExportSize> {
        val source = ImageDecoder.createSource(context.contentResolver, imageUri.toUri())
        var exportSize: ExportSize? = null
        val photo = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val width = info.size.width
            val height = info.size.height
            val size = ExportSize.of(canvasWidth = width, canvasHeight = height)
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

    /** 출력 영역을 빈틈없이 덮도록 비율을 유지해 키우고, 넘치는 부분은 가운데를 기준으로 자른다. */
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

    /** 화면의 스티커 레이어와 같은 규칙으로 놓는다. 한 변은 출력 너비에 대한 비율이고, 이미지는 비율을 유지해 맞춘다. */
    private fun Canvas.drawSticker(sticker: PlacedSticker, size: ExportSize) {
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
