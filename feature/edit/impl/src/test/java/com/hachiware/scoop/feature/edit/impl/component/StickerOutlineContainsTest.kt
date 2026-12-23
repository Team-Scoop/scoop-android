package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.hachiware.scoop.domain.edit.model.StickerTransform
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StickerOutlineContainsTest {
    private val area = IntSize(width = 1000, height = 500)

    /** 중심이 (500, 250)이고 한 변이 200인 스티커다. */
    private fun StickerOutline.contains(x: Float, y: Float, rotationDegrees: Float = 0f): Boolean = contains(
        position = Offset(x = x, y = y),
        transform = StickerTransform(
            centerX = 0.5f,
            centerY = 0.5f,
            scale = 0.2f,
            rotationDegrees = rotationDegrees,
        ),
        area = area,
    )

    @Test
    fun onlyInsideOutlineIsContained() {
        assertTrue(StickerOutline.Square.contains(x = 500f, y = 250f))
        assertTrue(StickerOutline.Square.contains(x = 595f, y = 155f))
        assertFalse(StickerOutline.Square.contains(x = 605f, y = 250f))
        assertFalse(StickerOutline.Square.contains(x = 500f, y = 145f))
    }

    @Test
    fun rotatedShapeIsUsed() {
        assertFalse(StickerOutline.Square.contains(x = 595f, y = 155f, rotationDegrees = 45f))
        assertTrue(StickerOutline.Square.contains(x = 630f, y = 250f, rotationDegrees = 45f))
    }

    @Test
    fun rotationIsClockwise() {
        // 오른쪽 절반만 보이는 스티커를 90도 돌리면 아래쪽 절반이 보인다.
        val right = StickerOutline(
            points = listOf(
                Offset(x = 0f, y = -0.5f),
                Offset(x = 0.5f, y = -0.5f),
                Offset(x = 0.5f, y = 0.5f),
                Offset(x = 0f, y = 0.5f),
            ),
        )

        assertTrue(right.contains(x = 500f, y = 320f, rotationDegrees = 90f))
        assertFalse(right.contains(x = 500f, y = 180f, rotationDegrees = 90f))
    }
}
