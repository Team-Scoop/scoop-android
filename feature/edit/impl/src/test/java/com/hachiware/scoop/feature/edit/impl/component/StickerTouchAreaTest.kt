package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.hachiware.scoop.domain.edit.model.StickerTransform
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StickerTouchAreaTest {
    /** 중심이 (500, 250)이고 한 변이 200인 스티커의 사방에 여백 20을 더한다. */
    private fun contains(x: Float, y: Float, rotationDegrees: Float = 0f): Boolean =
        StickerTransform(
            centerX = 0.5f,
            centerY = 0.5f,
            scale = 0.2f,
            rotationDegrees = rotationDegrees,
        ).touchAreaContains(
            position = Offset(x = x, y = y),
            area = IntSize(width = 1000, height = 500),
            insetPx = 20f,
        )

    @Test
    fun squareWithInsetIsTouchable() {
        assertTrue(contains(x = 500f, y = 250f))
        assertTrue(contains(x = 615f, y = 135f))
        assertFalse(contains(x = 625f, y = 250f))
        assertFalse(contains(x = 500f, y = 125f))
    }

    @Test
    fun touchAreaRotatesWithSticker() {
        assertFalse(contains(x = 615f, y = 135f, rotationDegrees = 45f))
        assertTrue(contains(x = 660f, y = 250f, rotationDegrees = 45f))
    }

    @Test
    fun rotationIsClockwise() {
        // 오른쪽 위 모서리는 시계 방향으로 돌리면 오른쪽으로 내려간다.
        assertTrue(contains(x = 650f, y = 210f, rotationDegrees = 30f))
        assertFalse(contains(x = 650f, y = 210f, rotationDegrees = -30f))
    }
}
