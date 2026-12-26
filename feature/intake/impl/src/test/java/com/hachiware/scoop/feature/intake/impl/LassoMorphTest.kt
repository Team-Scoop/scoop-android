package com.hachiware.scoop.feature.intake.impl

import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import com.hachiware.scoop.feature.intake.impl.contract.Prompt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class LassoMorphTest {
    private val contour = List(size = 80) { index ->
        val side = index % 20 / 20f * 0.4f
        when (index / 20) {
            0 -> ImagePoint(x = 0.3f + side, y = 0.3f)
            1 -> ImagePoint(x = 0.7f, y = 0.3f + side)
            2 -> ImagePoint(x = 0.7f - side, y = 0.7f)
            else -> ImagePoint(x = 0.3f, y = 0.7f - side)
        }
    }

    @Test
    fun lassoStartsAsDrawnWithoutClosingTheGap() {
        val start = ImagePoint(x = 0.2f, y = 0.2f)
        val end = ImagePoint(x = 0.2f, y = 0.5f)
        val morph = morphOf(
            prompt = Prompt.Lasso(
                points = listOf(
                    start,
                    ImagePoint(x = 0.8f, y = 0.2f),
                    ImagePoint(x = 0.8f, y = 0.8f),
                    ImagePoint(x = 0.2f, y = 0.8f),
                    end,
                ),
            ),
        )

        assertNear(expected = start, actual = morph.from.first())
        assertNear(expected = end, actual = morph.from.last())
    }

    @Test
    fun everyPromptEndsAsClosedOutline() {
        val line = listOf(ImagePoint(x = 0.35f, y = 0.5f), ImagePoint(x = 0.65f, y = 0.5f))
        val prompts = listOf(
            Prompt.Tap(point = ImagePoint(x = 0.5f, y = 0.5f)),
            Prompt.Paint(points = line),
            Prompt.Lasso(points = contour),
        )

        prompts.forEach { prompt ->
            val morph = morphOf(prompt = prompt)

            assertEquals(morph.from.size, morph.to.size)
            assertEquals(morph.to.first(), morph.to.last())
            assertEquals(0.3f, morph.to.minOf { it.x }, 0.01f)
            assertEquals(0.7f, morph.to.maxOf { it.x }, 0.01f)
        }
    }

    private fun morphOf(prompt: Prompt): LassoMorph = lassoMorphs(
        prompt = prompt,
        contours = listOf(element = contour),
        imageWidth = 1000,
        imageHeight = 1000,
    ).single()

    private fun assertNear(expected: ImagePoint, actual: ImagePoint) {
        val distance = hypot(x = expected.x - actual.x, y = expected.y - actual.y)
        assertTrue("$expected != $actual", distance < 0.001f)
    }
}
