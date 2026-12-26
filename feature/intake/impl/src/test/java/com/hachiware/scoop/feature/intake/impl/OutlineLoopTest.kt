package com.hachiware.scoop.feature.intake.impl

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class OutlineLoopTest {
    @Test
    fun loopStartsAtTopRightAndTurnsCounterclockwise() {
        for (outline in listOf(circle(), circle().asReversed())) {
            val loop = OutlineLoop(outline = outline, pointCount = 400)

            // 화면 좌표는 아래로 갈수록 y가 커진다.
            assertNear(expected = at(degrees = -45), actual = loop.points.atTurn(position = 0f))
            assertNear(expected = at(degrees = -135), actual = loop.points.atTurn(position = 0.25f))
            assertNear(expected = at(degrees = 135), actual = loop.points.atTurn(position = 0.5f))
        }
    }

    @Test
    fun atTurnWrapsAroundTheLoop() {
        val points = OutlineLoop(outline = circle(), pointCount = 400).points

        assertNear(
            expected = points.atTurn(position = 0.75f),
            actual = points.atTurn(position = -0.25f)
        )
        assertNear(
            expected = points.atTurn(position = 0.3f),
            actual = points.atTurn(position = 1.3f)
        )
    }

    @Test
    fun outwardDirectionsLeaveTheObjectForBothTurns() {
        for (loop in listOf(circle(), circle().asReversed())) {
            outwardDirections(loop = loop).forEachIndexed { index, direction ->
                assertNear(
                    expected = (loop[index] - Center) / Radius * 10f,
                    actual = direction * 10f
                )
            }
        }
    }

    @Test
    fun waveBendsIntoSShapeThroughTheCenter() {
        val points = wave(contours = listOf(element = circle()), sweep = 0.5f)

        assertNear(expected = Center, actual = points[32])
        // 두 끝을 잇는 직선의 서로 다른 쪽으로 휜다.
        val chord = points.last() - points.first()
        fun sideOf(point: Offset) =
            chord.x * (point.y - points.first().y) - chord.y * (point.x - points.first().x)
        assertTrue(sideOf(point = points[12]) * sideOf(point = points[52]) < 0f)
    }

    @Test
    fun waveEndsStayOutsideTheObject() {
        val triangle = listOf(
            Offset(x = 0f, y = 0f),
            Offset(x = 400f, y = 0f),
            Offset(x = 0f, y = 200f),
        )
        for (contour in listOf(circle(), triangle)) {
            for (step in 0..20) {
                val points = wave(contours = listOf(element = contour), sweep = step / 20f)
                for (end in listOf(points.first(), points.last())) {
                    assertTrue(
                        "$end",
                        outsideDistance(point = end, convex = contour) >= Clearance - 1f
                    )
                }
            }
        }
    }

    @Test
    fun hiddenWaveIsOutsideTheObjectBeforeAndAfterTheSweep() {
        for (sweep in listOf(0f, 1f)) {
            val points = wave(contours = listOf(element = circle()), sweep = sweep, hidden = 1f)

            assertTrue(points.all { outsideDistance(point = it, convex = circle()) > 0f })
        }
    }

    @Test
    fun waveCoversEveryPiece() {
        val left = circle(center = Offset(x = 100f, y = 100f), radius = 20f)
        val right = circle(center = Offset(x = 300f, y = 100f), radius = 20f)

        val points = (0..20).flatMap { wave(contours = listOf(left, right), sweep = it / 20f) }

        assertTrue(points.minOf { it.x } < 80f)
        assertTrue(points.maxOf { it.x } > 320f)
    }

    @Test
    fun traceFadesBehindTheHead() {
        assertEquals(1f, traceOpacity(position = 0.4f, head = 0.4f), 0.001f)
        assertEquals(0.75f, traceOpacity(position = 0.15f, head = 0.4f), 0.001f)
        assertEquals(0.5f, traceOpacity(position = 0.9f, head = 0.4f), 0.001f)
        // 머리 바로 앞은 꼬리의 끝이라 어둡다.
        assertTrue(traceOpacity(position = 0.45f, head = 0.4f) < 0.06f)
    }

    private fun wave(
        contours: List<List<Offset>>,
        sweep: Float,
        hidden: Float = 0f,
    ): List<Offset> {
        val boundary = WaveBoundary(contours = contours, clearance = Clearance)
        return List(size = 65) {
            boundary.wavePoint(sweep = sweep, fraction = it / 64f, hidden = hidden)
        }
    }

    /** 시계 방향으로 도는 볼록한 다각형 [convex]의 변에서 바깥으로 가장 멀리 떨어진 거리. */
    private fun outsideDistance(point: Offset, convex: List<Offset>): Float =
        convex.indices.maxOf { index ->
            val from = convex[index]
            val side = convex[(index + 1) % convex.size] - from
            (side.y * (point.x - from.x) - side.x * (point.y - from.y)) / side.getDistance()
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
        const val Clearance = 15f
    }
}
