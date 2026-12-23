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
    fun `가로나 세로로 빠르게 세 번 되돌아오면 털기다`() {
        listOf(Offset(x = 40f, y = 0f), Offset(x = 0f, y = 40f)).forEach { delta ->
            detector.reset()
            shake(delta = delta, swings = 3, durationMillis = 120)
            assertTrue(detector.isSwinging)
            assertFalse(detector.isShaken)

            swing(delta = -delta, durationMillis = 120)
            assertTrue(detector.isShaken)
        }
    }

    @Test
    fun `한 방향으로 빠르게 끌면 털기가 아니다`() {
        repeat(times = 10) { swing(delta = Offset(x = 100f, y = 60f), durationMillis = 60) }

        assertFalse(detector.isSwinging)
    }

    @Test
    fun `천천히 오가면 털기가 아니다`() {
        shake(delta = Offset(x = 80f, y = 0f), swings = 8, durationMillis = 400)

        assertFalse(detector.isShaken)
    }

    @Test
    fun `짧게 떨리면 털기가 아니다`() {
        shake(delta = Offset(x = 16f, y = 16f), swings = 12, durationMillis = 60)

        assertFalse(detector.isSwinging)
    }

    @Test
    fun `위치를 맞추려고 한 번 되돌아오면 터는 중으로 보지 않는다`() {
        shake(delta = Offset(x = 100f, y = 0f), swings = 2, durationMillis = 100)

        assertFalse(detector.isSwinging)
    }

    @Test
    fun `털기를 멈추고 시간이 지나면 터는 중이 아니다`() {
        shake(delta = Offset(x = 40f, y = 0f), swings = 5, durationMillis = 120)
        assertTrue(detector.isShaken)

        uptimeMillis += 1_000
        detector.move(delta = Offset(x = 1f, y = 0f), uptimeMillis = uptimeMillis)

        assertFalse(detector.isSwinging)
    }
}
