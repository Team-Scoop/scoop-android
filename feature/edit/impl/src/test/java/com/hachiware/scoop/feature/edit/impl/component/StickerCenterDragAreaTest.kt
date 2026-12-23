package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StickerCenterDragAreaTest {
    /** 핸들 지름 28, 원의 최대 반지름 24에서 스티커 중심 기준 [x], [y]를 오른쪽 아래 핸들 영역에서 누른다. */
    private fun isCenterDrag(x: Float, y: Float, handleOffset: Float): Boolean = isInCenterDragArea(
        fromHandleCenter = Offset(x = x - handleOffset, y = y - handleOffset),
        corner = Offset(x = 1f, y = 1f),
        handleOffsetPx = handleOffset,
        handleRadiusPx = 14f,
        maxRadiusPx = 24f,
    )

    @Test
    fun centerOfSmallStickerIsDraggable() {
        // 한 변이 36인 스티커는 중심에서 핸들 중심까지 가로·세로 22다.
        assertTrue(isCenterDrag(x = 0f, y = 0f, handleOffset = 22f))
        assertTrue(isCenterDrag(x = 12f, y = 12f, handleOffset = 22f))
    }

    @Test
    fun visibleHandleOfSmallStickerStillResizes() {
        // 핸들에서 중심 쪽 끝은 중심에서 약 17 떨어져 있다.
        assertFalse(isCenterDrag(x = 13f, y = 13f, handleOffset = 22f))
        assertFalse(isCenterDrag(x = 22f, y = 22f, handleOffset = 22f))
    }

    @Test
    fun radiusIsCappedForLargeSticker() {
        assertTrue(isCenterDrag(x = 24f, y = 0f, handleOffset = 100f))
        assertFalse(isCenterDrag(x = 25f, y = 0f, handleOffset = 100f))
    }
}
