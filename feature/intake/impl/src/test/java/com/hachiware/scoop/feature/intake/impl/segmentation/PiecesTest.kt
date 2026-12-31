package com.hachiware.scoop.feature.intake.impl.segmentation

import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import com.hachiware.scoop.feature.intake.impl.contract.Prompt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PiecesTest {
    // 50x50 조각 셋. 1번과 2번의 간격은 긴 변의 1/10, 2번과 3번의 간격은 6/10이다.
    private val pieces = Mask(
        width = 200,
        height = 100,
        values = FloatArray(size = 20_000) {
            val x = it % 200
            val isPiece = x in 10..59 || x in 65..114 || x in 145..194
            if (it / 200 in 20..69 && isPiece) 1f else 0f
        },
    ).toPieces()

    @Test
    fun tapSelectsNearbyPiecesTogether() {
        assertEquals(setOf(1, 2), pieces.select(prompt = tap(x = 30, y = 40)))
        assertEquals(setOf(3), pieces.select(prompt = tap(x = 170, y = 40)))
    }

    @Test
    fun tapOutsideSelectsNearestPieceWithinRange() {
        assertEquals(setOf(3), pieces.select(prompt = tap(x = 170, y = 80)))
        assertEquals(emptySet<Int>(), pieces.select(prompt = tap(x = 170, y = 95)))
    }

    @Test
    fun lassoSelectsPiecesMostlyInside() {
        // 2번은 모두, 3번은 1/5만 들어간다.
        assertEquals(setOf(2), pieces.select(prompt = lasso(left = 62, right = 155)))
    }

    @Test
    fun lassoDrawnTwiceSelectsTheSamePieces() {
        val once = lasso(left = 62, right = 155)
        val twice = Prompt.Lasso(points = once.points + once.points)

        assertEquals(setOf(2), pieces.select(prompt = twice))
    }

    @Test
    fun evenlySplitPiecesAreNotSingleObject() {
        assertTrue(pieces.isSingleObject(selected = setOf(element = 1)))
        assertFalse(pieces.isSingleObject(selected = setOf(1, 2, 3)))
    }

    @Test
    fun toMaskKeepsOnlySelectedPieces() {
        assertEquals(
            PixelRect(left = 145, top = 20, right = 195, bottom = 70),
            pieces.toMask(selected = setOf(element = 3)).objectBounds(),
        )
    }

    @Test
    fun boundsOfSelectedPiecesMatchTheirMask() {
        listOf(setOf(element = 2), setOf(1, 3), setOf(1, 2, 3)).forEach { selected ->
            assertEquals(
                pieces.toMask(selected = selected).objectBounds(),
                pieces.boundsOf(selected = selected),
            )
        }
    }

    @Test
    fun innerPointsStayAwayFromTheEdge() {
        val points = pieces.mask.innerPoints(
            rect = PixelRect(left = 0, top = 0, right = 60, bottom = 100),
            gridSize = 1,
        )

        val point = points.single()
        assertTrue(point.x in 33..36)
        assertTrue(point.y in 43..46)
    }

    private fun tap(x: Int, y: Int): Prompt.Tap = Prompt.Tap(point = pointAt(x = x, y = y))

    private fun lasso(left: Int, right: Int): Prompt.Lasso = Prompt.Lasso(
        points = listOf(
            ImagePoint(x = left / 200f, y = 0f),
            ImagePoint(x = right / 200f, y = 0f),
            ImagePoint(x = right / 200f, y = 1f),
            ImagePoint(x = left / 200f, y = 1f),
        ),
    )

    private fun pointAt(x: Int, y: Int): ImagePoint =
        ImagePoint(x = (x + 0.5f) / 200, y = (y + 0.5f) / 100)
}
