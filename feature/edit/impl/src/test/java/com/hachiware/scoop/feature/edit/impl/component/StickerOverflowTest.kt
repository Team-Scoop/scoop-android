package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.hachiware.scoop.domain.edit.model.StickerTransform
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StickerOverflowTest {
    private val area = IntSize(width = 1000, height = 500)
    private val tolerancePx = 32f

    private fun transform(centerX: Float, centerY: Float, rotationDegrees: Float = 0f) = StickerTransform(
        centerX = centerX,
        centerY = centerY,
        scale = 0.2f,
        rotationDegrees = rotationDegrees,
    )

    private fun overflows(transform: StickerTransform): Boolean =
        StickerOutline.Square.overflows(transform = transform, area = area, tolerancePx = tolerancePx)

    @Test
    fun `사진 안에 있거나 가장자리에 맞닿으면 벗어난 것이 아니다`() {
        assertFalse(overflows(transform = transform(centerX = 0.5f, centerY = 0.5f)))
        assertFalse(overflows(transform = transform(centerX = 0.1f, centerY = 0.2f)))
        assertFalse(overflows(transform = transform(centerX = 0.9f, centerY = 0.8f)))
    }

    @Test
    fun `여유 안에서 나가면 벗어난 것이 아니다`() {
        assertFalse(overflows(transform = transform(centerX = 0.07f, centerY = 0.5f)))
        assertFalse(overflows(transform = transform(centerX = 0.5f, centerY = 0.86f)))
    }

    @Test
    fun `상하좌우 어느 쪽이든 여유보다 많이 나가면 벗어난 것이다`() {
        assertTrue(overflows(transform = transform(centerX = 0.06f, centerY = 0.5f)))
        assertTrue(overflows(transform = transform(centerX = 0.94f, centerY = 0.5f)))
        assertTrue(overflows(transform = transform(centerX = 0.5f, centerY = 0.12f)))
        assertTrue(overflows(transform = transform(centerX = 0.5f, centerY = 0.88f)))
    }

    @Test
    fun `회전해서 모서리가 나가면 벗어난 것이다`() {
        assertTrue(overflows(transform = transform(centerX = 0.1f, centerY = 0.5f, rotationDegrees = 45f)))
    }

    @Test
    fun `투명한 여백만 나가면 벗어난 것이 아니다`() {
        val half = StickerOutline(
            points = listOf(
                Offset(x = -0.25f, y = -0.25f),
                Offset(x = 0.25f, y = -0.25f),
                Offset(x = 0.25f, y = 0.25f),
                Offset(x = -0.25f, y = 0.25f),
            ),
        )

        assertFalse(
            half.overflows(
                transform = transform(centerX = 0.06f, centerY = 0.5f),
                area = area,
                tolerancePx = tolerancePx,
            ),
        )
    }
}
