package com.hachiware.scoop.feature.intake.impl.segmentation

import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import com.hachiware.scoop.feature.intake.impl.contract.Prompt
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val Size = 1000

class DragPromptTest {
    @Test
    fun surroundingPathsAreLasso() {
        assertLasso(points = arc(degrees = 350))
        assertLasso(points = arc(degrees = 280))
        assertLasso(points = arc(degrees = 720))
        // 길고 좁은 고리
        assertLasso(
            points = line(
                0.1f to 0.45f,
                0.9f to 0.45f,
                0.9f to 0.55f,
                0.1f to 0.55f,
                0.1f to 0.47f,
            ),
        )
        // ㄴ자 객체를 따라 두른 선
        assertLasso(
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
    }

    @Test
    fun rubbingPathsArePaint() {
        assertPaint(points = arc(degrees = 180))
        assertPaint(points = line(0.2f to 0.5f, 0.8f to 0.5f))
        // 왕복한 선
        assertPaint(points = line(0.2f to 0.5f, 0.8f to 0.52f, 0.2f to 0.54f))
        // 지그재그
        assertPaint(
            points = line(
                0.2f to 0.2f,
                0.8f to 0.3f,
                0.2f to 0.4f,
                0.8f to 0.5f,
                0.2f to 0.6f,
                0.8f to 0.7f,
            ),
        )
    }

    @Test
    fun handTremorDoesNotTurnLassoIntoPaint() = assertLasso(
        points = arc(degrees = 350).mapIndexed { index, point ->
            val offset = if (index % 2 == 0) 0.002f else -0.002f
            ImagePoint(x = point.x + offset, y = point.y - offset)
        },
    )

    @Test
    fun shapeIsMeasuredInPixelsNotRatios() {
        // 비율 좌표로는 원이지만, 아주 넓은 사진에서는 납작하게 왕복한 선이다.
        val points = arc(degrees = 350)
        assertEquals(
            Prompt.Paint(points = points),
            dragPromptOf(points = points, width = 30_000, height = Size),
        )
    }

    @Test
    fun earlyReleasedZigzagSelectsObjectAsPaint() {
        // 큰 조각의 위쪽만 문지르다 손을 떼어, 올가미였다면 절반을 덮지 못해 고르지 못한다.
        val points = line(0.2f to 0.2f, 0.8f to 0.25f, 0.25f to 0.5f, 0.5f to 0.5f)
        val pieces = Mask(
            width = 100,
            height = 100,
            values = FloatArray(size = 100 * 100) {
                if (it % 100 in 10 until 90 && it / 100 in 10 until 90) 1f else 0f
            },
        ).toPieces()

        val prompt = dragPromptOf(points = points, width = 100, height = 100)
        assertEquals(Prompt.Paint(points = points), prompt)
        assertEquals(setOf(element = 1), pieces.select(prompt = prompt))
        assertEquals(emptySet<Int>(), pieces.select(prompt = Prompt.Lasso(points = points)))
    }

    private fun assertLasso(points: List<ImagePoint>) = assertEquals(
        Prompt.Lasso(points = points),
        dragPromptOf(points = points, width = Size, height = Size),
    )

    private fun assertPaint(points: List<ImagePoint>) = assertEquals(
        Prompt.Paint(points = points),
        dragPromptOf(points = points, width = Size, height = Size),
    )

    private fun arc(degrees: Int): List<ImagePoint> = (0..degrees step 5).map {
        val angle = it * PI / 180
        ImagePoint(
            x = 0.5f + 0.3f * cos(x = angle).toFloat(),
            y = 0.5f + 0.3f * sin(x = angle).toFloat(),
        )
    }

    private fun line(vararg corners: Pair<Float, Float>): List<ImagePoint> =
        corners.toList().zipWithNext().flatMap { (from, to) ->
            List(size = 20) { step ->
                val fraction = step / 20f
                ImagePoint(
                    x = from.first + (to.first - from.first) * fraction,
                    y = from.second + (to.second - from.second) * fraction,
                )
            }
        } + ImagePoint(x = corners.last().first, y = corners.last().second)
}
