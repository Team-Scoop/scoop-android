package com.hachiware.scoop.feature.intake.impl.segmentation

import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import com.hachiware.scoop.feature.intake.impl.contract.Prompt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptGeometryTest {
    private val triangle = Prompt.Lasso(
        points = listOf(
            ImagePoint(x = 0f, y = 0f),
            ImagePoint(x = 1f, y = 0f),
            ImagePoint(x = 0f, y = 1f),
        ),
    )

    @Test
    fun lassoSeedsAreInsideTheClosedPath() {
        val seeds = triangle.seeds(imageWidth = 100, imageHeight = 100)

        assertTrue(seeds.isNotEmpty())
        assertTrue(seeds.all { it.x + it.y <= 100 })
    }

    @Test
    fun lassoSeedsDoNotDependOnTheNumberOfTurns() {
        val once = triangle.seeds(imageWidth = 100, imageHeight = 100)

        listOf(2, 3).forEach { turns ->
            val lasso = Prompt.Lasso(points = List(size = turns) { triangle.points }.flatten())
            assertEquals(once, lasso.seeds(imageWidth = 100, imageHeight = 100))
            val reversed = Prompt.Lasso(points = lasso.points.asReversed())
            assertEquals(once, reversed.seeds(imageWidth = 100, imageHeight = 100))
        }
    }

    @Test
    fun lassoDensePointsReturnToStart() {
        val points = triangle.densePoints(imageWidth = 100, imageHeight = 100)

        assertEquals(points.first(), points.last())
        assertTrue(points.size > triangle.points.size)
    }

    @Test
    fun paintDensePointsKeepBothEndsWithoutClosing() {
        val paint = Prompt.Paint(
            points = listOf(ImagePoint(x = 0f, y = 0.5f), ImagePoint(x = 1f, y = 0.5f)),
        )

        val points = paint.densePoints(imageWidth = 80, imageHeight = 80)

        assertEquals(paint.points.first(), points.first())
        assertEquals(paint.points.last(), points.last())
        assertEquals(11, points.size)
    }

    @Test
    fun includeCoversTapButNotLasso() {
        val bounds = PixelRect(left = 40, top = 40, right = 60, bottom = 60)
        val tap = Prompt.Tap(point = ImagePoint(x = 0.1f, y = 0.5f))

        assertEquals(
            PixelRect(left = 10, top = 40, right = 60, bottom = 60),
            bounds.include(prompt = tap, imageWidth = 100, imageHeight = 100),
        )
        assertEquals(bounds, bounds.include(prompt = triangle, imageWidth = 100, imageHeight = 100))
    }
}
