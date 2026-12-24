package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StickerShakeDetectorTest {
    private val detector = StickerShakeDetector(minSwingPx = 24f)
    private var uptimeMillis = 0L

    /** 손가락 이벤트처럼 한 번 오가는 움직임을 네 번에 나눠 보낸다. */
    private fun swing(delta: Offset, durationMillis: Long) {
        repeat(times = 4) {
            uptimeMillis += durationMillis / 4
            detector.move(delta = delta / 4f, uptimeMillis = uptimeMillis)
        }
    }

    private fun shake(delta: Offset, swings: Int, durationMillis: Long) {
        repeat(times = swings) { index ->
            swing(delta = if (index % 2 == 0) delta else -delta, durationMillis = durationMillis)
        }
    }

    @Test
    fun threeFastReversalsOnEitherAxisAreShake() {
        listOf(
            elements = arrayOf(
                Offset(x = 40f, y = 0f),
                Offset(x = 0f, y = 40f)
            )
        ).forEach { delta ->
            detector.reset()
            shake(delta = delta, swings = 3, durationMillis = 120)
            assertTrue(detector.isSwinging)
            assertFalse(detector.isShaken)

            swing(delta = -delta, durationMillis = 120)
            assertTrue(detector.isShaken)
        }
    }

    @Test
    fun fastDragInOneDirectionIsNotShake() {
        repeat(times = 10) { swing(delta = Offset(x = 100f, y = 60f), durationMillis = 60) }

        assertFalse(detector.isSwinging)
    }

    @Test
    fun slowSwingsAreNotShake() {
        shake(delta = Offset(x = 80f, y = 0f), swings = 8, durationMillis = 400)

        assertFalse(detector.isShaken)
    }

    @Test
    fun shortJitterIsNotShake() {
        shake(delta = Offset(x = 16f, y = 16f), swings = 12, durationMillis = 60)

        assertFalse(detector.isSwinging)
    }

    @Test
    fun singleReversalWhilePositioningIsNotSwinging() {
        shake(delta = Offset(x = 100f, y = 0f), swings = 2, durationMillis = 100)

        assertFalse(detector.isSwinging)
    }

    @Test
    fun swingingEndsAfterPause() {
        shake(delta = Offset(x = 40f, y = 0f), swings = 5, durationMillis = 120)
        assertTrue(detector.isShaken)

        uptimeMillis += 1_000
        detector.move(delta = Offset(x = 1f, y = 0f), uptimeMillis = uptimeMillis)

        assertFalse(detector.isSwinging)
    }
}
