package com.hachiware.scoop.feature.intake.demo.lab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val Size = 1000

class DragJudgeTest {
    @Test
    fun closedCircleIsLasso() = assertShape(
        expected = DragShape.Lasso,
        isAmbiguous = false,
        points = arc(degrees = 350),
    )

    @Test
    fun circleDrawnTwiceIsLasso() = assertShape(
        expected = DragShape.Lasso,
        isAmbiguous = false,
        points = arc(degrees = 720),
    )

    @Test
    fun partlyOpenCircleIsAmbiguousLasso() = assertShape(
        expected = DragShape.Lasso,
        isAmbiguous = true,
        points = arc(degrees = 280),
    )

    @Test
    fun halfCircleIsPaint() = assertShape(
        expected = DragShape.Paint,
        isAmbiguous = false,
        points = arc(degrees = 180),
    )

    @Test
    fun straightLineIsPaint() = assertShape(
        expected = DragShape.Paint,
        isAmbiguous = false,
        points = line(0.2f to 0.5f, 0.8f to 0.5f),
    )

    @Test
    fun lineDrawnBackAndForthIsPaint() = assertShape(
        expected = DragShape.Paint,
        isAmbiguous = false,
        points = line(0.2f to 0.5f, 0.8f to 0.52f, 0.2f to 0.54f),
    )

    @Test
    fun zigzagIsPaint() = assertShape(
        expected = DragShape.Paint,
        isAmbiguous = false,
        points = line(
            0.2f to 0.2f,
            0.8f to 0.3f,
            0.2f to 0.4f,
            0.8f to 0.5f,
            0.2f to 0.6f,
            0.8f to 0.7f,
        ),
    )

    @Test
    fun longNarrowLoopIsLasso() = assertShape(
        expected = DragShape.Lasso,
        isAmbiguous = false,
        points = line(
            0.1f to 0.45f,
            0.9f to 0.45f,
            0.9f to 0.55f,
            0.1f to 0.55f,
            0.1f to 0.47f,
        ),
    )

    @Test
    fun loopAlongConcaveObjectIsLasso() = assertShape(
        expected = DragShape.Lasso,
        isAmbiguous = false,
        points = line(
            0.2f to 0.2f,
            0.4f to 0.2f,
            0.4f to 0.6f,
            0.8f to 0.6f,
            0.8f to 0.8f,
            0.2f to 0.8f,
            0.2f to 0.25f,
        ),
    )

    @Test
    fun handTremorDoesNotTurnLassoIntoPaint() {
        val shaken = arc(degrees = 350).mapIndexed { index, point ->
            val offset = if (index % 2 == 0) 0.002f else -0.002f
            PromptPoint(x = point.x + offset, y = point.y - offset)
        }
        assertShape(expected = DragShape.Lasso, isAmbiguous = false, points = shaken)
    }

    @Test
    fun shapeIsMeasuredInPixelsNotRatios() {
        // 비율 좌표로는 원이지만, 아주 넓은 사진에서는 납작하게 왕복한 선이다.
        val judgement = judgeDrag(points = arc(degrees = 350), width = 30_000, height = Size)
        assertEquals(DragShape.Paint, judgement.shape)
    }

    @Test
    fun lassoIsKeptNearTheLimitWhileDrawing() {
        val points = arc(degrees = 235)
        val fresh = judgeDrag(points = points, width = Size, height = Size)
        val continued = judgeDrag(
            points = points,
            width = Size,
            height = Size,
            previous = DragShape.Lasso,
        )
        assertEquals(DragShape.Paint, fresh.shape)
        assertEquals(DragShape.Lasso, continued.shape)
    }

    @Test
    fun motionlessPathIsJudgedWithoutInvalidNumbers() {
        val point = PromptPoint(x = 0.5f, y = 0.5f)
        val judgement = judgeDrag(points = listOf(point, point), width = Size, height = Size)
        assertEquals(DragShape.Paint, judgement.shape)
        assertFalse(judgement.gapRatio.isNaN())
        assertTrue(judgement.roundness == 0f)
    }

    @Test
    fun earlyReleasedZigzagSelectsObjectAsPaint() {
        // 큰 조각의 위쪽만 문지르다 손을 떼어, 올가미였다면 절반을 덮지 못해 고르지 못한다.
        val points = line(0.2f to 0.2f, 0.8f to 0.25f, 0.25f to 0.5f, 0.5f to 0.5f)
        val judgement = judgeDrag(points = points, width = 100, height = 100)
        assertEquals(DragShape.Paint, judgement.shape)
        val pieces = Mask(
            width = 100,
            height = 100,
            values = FloatArray(size = 100 * 100) {
                if (it % 100 in 10 until 90 && it / 100 in 10 until 90) 1f else 0f
            },
        ).toPieces()
        val lasso = Prompt.Lasso(points = points)

        assertEquals(emptySet<Int>(), pieces.select(prompt = lasso))
        val fallback = checkNotNull(value = lasso.toPaintFallback())
        assertEquals(setOf(element = 1), pieces.select(prompt = fallback))
    }

    @Test
    fun onlyLassoHasPaintFallback() {
        val points = arc(degrees = 350)
        assertNull(Prompt.Paint(points = points).toPaintFallback())
        assertNull(Prompt.Tap(point = points.first()).toPaintFallback())
    }

    private fun assertShape(expected: DragShape, isAmbiguous: Boolean, points: List<PromptPoint>) {
        val judgement = judgeDrag(points = points, width = Size, height = Size)
        assertEquals(judgement.toString(), expected, judgement.shape)
        assertEquals(judgement.toString(), isAmbiguous, judgement.isAmbiguous)
    }

    private fun arc(degrees: Int): List<PromptPoint> = (0..degrees step 5).map {
        val angle = it * PI / 180
        PromptPoint(
            x = 0.5f + 0.3f * cos(x = angle).toFloat(),
            y = 0.5f + 0.3f * sin(x = angle).toFloat(),
        )
    }

    private fun line(vararg corners: Pair<Float, Float>): List<PromptPoint> =
        corners.toList().zipWithNext().flatMap { (from, to) ->
            List(size = 20) { step ->
                val fraction = step / 20f
                PromptPoint(
                    x = from.first + (to.first - from.first) * fraction,
                    y = from.second + (to.second - from.second) * fraction,
                )
            }
        } + PromptPoint(x = corners.last().first, y = corners.last().second)
}
