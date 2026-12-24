package com.hachiware.scoop.feature.edit.impl.canvas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.feature.edit.impl.sticker.StickerOutline
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StickerOverflowTest {
    private val area = IntSize(width = 1000, height = 500)
    private val tolerancePx = 32f

    private fun transform(centerX: Float, centerY: Float, rotationDegrees: Float = 0f) =
        StickerTransform(
            centerX = centerX,
            centerY = centerY,
            scale = 0.2f,
            rotationDegrees = rotationDegrees,
        )

    private fun overflows(transform: StickerTransform): Boolean =
        StickerOutline.Square.overflows(
            transform = transform,
            area = area,
            tolerancePx = tolerancePx
        )

    @Test
    fun insideOrTouchingEdgeDoesNotOverflow() {
        assertFalse(overflows(transform = transform(centerX = 0.5f, centerY = 0.5f)))
        assertFalse(overflows(transform = transform(centerX = 0.1f, centerY = 0.2f)))
        assertFalse(overflows(transform = transform(centerX = 0.9f, centerY = 0.8f)))
    }

    @Test
    fun withinToleranceDoesNotOverflow() {
        assertFalse(overflows(transform = transform(centerX = 0.07f, centerY = 0.5f)))
        assertFalse(overflows(transform = transform(centerX = 0.5f, centerY = 0.86f)))
    }

    @Test
    fun beyondToleranceOnAnySideOverflows() {
        assertTrue(overflows(transform = transform(centerX = 0.06f, centerY = 0.5f)))
        assertTrue(overflows(transform = transform(centerX = 0.94f, centerY = 0.5f)))
        assertTrue(overflows(transform = transform(centerX = 0.5f, centerY = 0.12f)))
        assertTrue(overflows(transform = transform(centerX = 0.5f, centerY = 0.88f)))
    }

    @Test
    fun rotatedCornerOutsideOverflows() {
        assertTrue(
            overflows(
                transform = transform(
                    centerX = 0.1f,
                    centerY = 0.5f,
                    rotationDegrees = 45f
                )
            )
        )
    }

    @Test
    fun transparentMarginOutsideDoesNotOverflow() {
        val half = StickerOutline(
            points = listOf(
                elements = arrayOf(
                    Offset(x = -0.25f, y = -0.25f),
                    Offset(x = 0.25f, y = -0.25f),
                    Offset(x = 0.25f, y = 0.25f),
                    Offset(x = -0.25f, y = 0.25f),
                ),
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
