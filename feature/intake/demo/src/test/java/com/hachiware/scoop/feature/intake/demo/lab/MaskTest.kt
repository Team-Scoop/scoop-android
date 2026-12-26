package com.hachiware.scoop.feature.intake.demo.lab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MaskTest {
    @Test
    fun keepSelectedKeepsOnlyTappedPiece() {
        val mask = maskOf("##..#", "##..#")

        val selected = mask.keepSelected(seeds = listOf(element = PixelPoint(x = 4, y = 0)))

        assertEquals(listOf("....#", "....#"), selected.toRows())
    }

    @Test
    fun keepSelectedFallsBackToLargestPieceWhenTapMisses() {
        val mask = maskOf("##..#", "##..#")

        val selected = mask.keepSelected(seeds = listOf(element = PixelPoint(x = 2, y = 0)))

        assertEquals(listOf("##...", "##..."), selected.toRows())
    }

    @Test
    fun fillHolesKeepsHolesLargerThanLimitAndOutside() {
        val mask = maskOf("#######", "#.##..#", "####..#", "#######", ".......")

        val filled = mask.fillHoles(maxAreaRatio = 0.05f)

        assertEquals(
            listOf("#######", "####..#", "####..#", "#######", "......."),
            filled.toRows(),
        )
    }

    @Test
    fun fillHolesWithoutLimitKeepsOpenHoles() {
        val mask = maskOf("#########", "#..#..#..", "#..#..#..", "#########")

        val filled = mask.fillHoles(maxAreaRatio = Float.POSITIVE_INFINITY)

        assertEquals(
            listOf("#########", "#######..", "#######..", "#########"),
            filled.toRows(),
        )
    }

    @Test
    fun fillHolesMakesTranslucentRimOpaque() {
        val rim = 0.55f
        val mask = Mask(
            width = 7,
            height = 3,
            values = floatArrayOf(
                1f, 1f, 1f, 1f, 1f, 1f, rim,
                1f, 1f, rim, 0f, rim, 1f, rim,
                1f, 1f, 1f, 1f, 1f, 1f, rim,
            ),
        )

        val filled = mask.fillHoles(maxAreaRatio = Float.POSITIVE_INFINITY)

        val expectedRow = listOf(1f, 1f, 1f, 1f, 1f, 1f, rim)
        assertEquals(List(size = 3) { expectedRow }.flatten(), filled.values.toList())
    }

    @Test
    fun objectBoundsExcludesRightAndBottomEdges() {
        assertEquals(
            PixelRect(left = 1, top = 1, right = 3, bottom = 2),
            maskOf("....", ".##.", "....").objectBounds(),
        )
        assertNull(maskOf("..", "..").objectBounds())
    }

    @Test
    fun expandStaysInsideImage() {
        val rect = PixelRect(left = 0, top = 40, right = 100, bottom = 90)

        assertEquals(
            PixelRect(left = 0, top = 30, right = 110, bottom = 95),
            rect.expand(ratio = 0.1f, imageWidth = 200, imageHeight = 95),
        )
    }

    @Test
    fun clippingIgnoresImageEdges() {
        val crop = PixelRect(left = 0, top = 10, right = 50, bottom = 60)

        assertEquals(
            false,
            PixelRect(left = 0, top = 11, right = 49, bottom = 59)
                .isClippedBy(rect = crop, imageWidth = 100, imageHeight = 100),
        )
        assertEquals(
            true,
            PixelRect(left = 5, top = 11, right = 50, bottom = 59)
                .isClippedBy(rect = crop, imageWidth = 100, imageHeight = 100),
        )
    }

    @Test
    fun placeAtMovesMaskToRect() {
        val rect = PixelRect(left = 1, top = 1, right = 3, bottom = 2)

        assertEquals(
            listOf("....", ".##.", "...."),
            maskOf("##").placeAt(rect = rect, width = 4, height = 3).toRows(),
        )
    }

    @Test
    fun overlapIsIntersectionOverUnion() {
        assertEquals(1f / 3f, maskOf("##.").overlapWith(other = maskOf(".##")), 0.001f)
        assertEquals(1f, maskOf("...").overlapWith(other = maskOf("...")), 0.001f)
    }

    private fun maskOf(vararg rows: String): Mask = Mask(
        width = rows.first().length,
        height = rows.size,
        values = rows.joinToString(separator = "").map { if (it == '#') 1f else 0f }.toFloatArray(),
    )

    private fun Mask.toRows(): List<String> =
        values.map { if (it >= ObjectThreshold) '#' else '.' }
            .chunked(size = width)
            .map { it.joinToString(separator = "") }
}
