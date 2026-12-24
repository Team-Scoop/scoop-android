package com.hachiware.scoop.feature.edit.impl.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RotationMagnetTest {
    private fun magnet(rotationDegrees: Float) =
        RotationMagnet().apply { start(rotationDegrees = rotationDegrees) }

    private fun assertDegrees(expected: Float, actual: Float) =
        assertEquals(expected, actual, 0.001f)

    @Test
    fun snapsWhenReachingEveryRightAngle() {
        listOf(-90f, 0f, 90f, 180f, 270f, 360f).forEach { target ->
            val clockwise = magnet(rotationDegrees = target - 3f).rotate(delta = 4f)
            assertTrue(clockwise.snapped)
            assertDegrees(expected = 3f, actual = clockwise.delta)

            val counterclockwise = magnet(rotationDegrees = target + 3f).rotate(delta = -4f)
            assertTrue(counterclockwise.snapped)
            assertDegrees(expected = -3f, actual = counterclockwise.delta)
        }
    }

    @Test
    fun doesNotPullBeforeReachingRightAngle() {
        val moved = magnet(rotationDegrees = 80f).rotate(delta = 9f)
        assertFalse(moved.snapped)
        assertDegrees(expected = 9f, actual = moved.delta)
    }

    @Test
    fun staysUntilFingerTurnsPastHoldThenCatchesUp() {
        val magnet = magnet(rotationDegrees = 0f)
        repeat(times = 4) {
            val held = magnet.rotate(delta = 1f)
            assertDegrees(expected = 0f, actual = held.delta)
            assertFalse(held.snapped)
        }
        val left = magnet.rotate(delta = 1f)
        assertDegrees(expected = 5f, actual = left.delta)
        assertDegrees(expected = -5f, actual = left.released)
        assertDegrees(expected = 1f, actual = magnet.rotate(delta = 1f).delta)
    }

    @Test
    fun fastTurnPastHoldIsNotCaught() {
        val moved = magnet(rotationDegrees = 80f).rotate(delta = 20f)
        assertFalse(moved.snapped)
        assertDegrees(expected = 20f, actual = moved.delta)
    }
}
