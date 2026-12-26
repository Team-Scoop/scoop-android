package com.hachiware.scoop.feature.intake.impl

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class OutlineLoopTest {
    @Test
    fun loopStartsAtTopRightAndTurnsCounterclockwise() {
        for (outline in listOf(circle(), circle().asReversed())) {
            val loop = OutlineLoop(outline = outline, pointCount = 400)

            // 화면 좌표는 아래로 갈수록 y가 커진다.
            assertNear(expected = at(degrees = -45), actual = loop.pointAt(position = 0f))
            assertNear(expected = at(degrees = -135), actual = loop.pointAt(position = 0.25f))
            assertNear(expected = at(degrees = 135), actual = loop.pointAt(position = 0.5f))
        }
    }

    @Test
    fun pointAtWrapsAroundTheLoop() {
        val loop = OutlineLoop(outline = circle(), pointCount = 400)

        assertNear(expected = loop.pointAt(position = 0.75f), actual = loop.pointAt(position = -0.25f))
        assertNear(expected = loop.pointAt(position = 0.3f), actual = loop.pointAt(position = 1.3f))
    }

    @Test
    fun outwardDirectionsLeaveTheObjectForBothTurns() {
        for (loop in listOf(circle(), circle().asReversed())) {
            outwardDirections(loop = loop).forEachIndexed { index, direction ->
                assertNear(expected = (loop[index] - Center) / Radius * 10f, actual = direction * 10f)
            }
        }
    }

    @Test
    fun waveBendsIntoSShapeThroughTheCenter() {
        val boundary = waveBoundary(contours = listOf(element = circle()))
        val points = List(size = 65) { boundary.wavePoint(sweep = 0.5f, fraction = it / 64f) }

        // 양 끝은 마주 보는 테두리 위에 있고, 가운데는 중심을 지난다.
        assertNear(expected = at(degrees = -135), actual = points.first())
        assertNear(expected = at(degrees = 45), actual = points.last())
        assertNear(expected = Center, actual = points[32])
        // 두 끝을 잇는 직선의 서로 다른 쪽으로 휜다.
        val chord = points.last() - points.first()
        fun sideOf(point: Offset) =
            chord.x * (point.y - points.first().y) - chord.y * (point.x - points.first().x)
        assertTrue(sideOf(point = points[12]) * sideOf(point = points[52]) < 0f)
        assertTrue(abs(x = sideOf(point = points[12])) > 0f)
    }

    @Test
    fun waveCoversEveryPiece() {
        val left = circle(center = Offset(x = 100f, y = 100f), radius = 20f)
        val right = circle(center = Offset(x = 300f, y = 100f), radius = 20f)

        val points = waveBoundary(contours = listOf(left, right)).points

        assertTrue(points.minOf { it.x } < 100f)
        assertTrue(points.maxOf { it.x } > 300f)
    }

    @Test
    fun traceFadesBehindTheHead() {
        assertEquals(1f, traceOpacity(position = 0.4f, head = 0.4f), 0.001f)
        assertEquals(0.75f, traceOpacity(position = 0.15f, head = 0.4f), 0.001f)
        assertEquals(0.5f, traceOpacity(position = 0.9f, head = 0.4f), 0.001f)
        // 머리 바로 앞은 꼬리의 끝이라 어둡다.
        assertTrue(traceOpacity(position = 0.45f, head = 0.4f) < 0.06f)
    }

    private fun circle(center: Offset = Center, radius: Float = Radius): List<Offset> =
        List(size = 360) { at(degrees = it, center = center, radius = radius) }

    private fun at(degrees: Int, center: Offset = Center, radius: Float = Radius): Offset {
        val angle = degrees * PI / 180
        return center + Offset(
            x = (radius * cos(x = angle)).toFloat(),
            y = (radius * sin(x = angle)).toFloat(),
        )
    }

    private fun assertNear(expected: Offset, actual: Offset) {
        assertTrue("$expected != $actual", (expected - actual).getDistance() < 2f)
    }

    private companion object {
        val Center = Offset(x = 200f, y = 200f)
        const val Radius = 100f
    }
}
