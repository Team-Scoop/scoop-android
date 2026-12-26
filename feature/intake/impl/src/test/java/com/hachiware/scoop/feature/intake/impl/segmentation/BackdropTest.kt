package com.hachiware.scoop.feature.intake.impl.segmentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackdropTest {
    @Test
    fun solidBackdropIsErasedButEnclosedBackdropColorStays() {
        val backdrop = backdropOf { x, y ->
            val isRing = x in 20..59 && y in 20..59 && !(x in 30..49 && y in 30..49)
            if (isRing) Black else White
        }

        assertEquals(BackdropKind.Solid, backdrop.kind)
        assertTrue(backdrop.objects.isObjectAt(x = 25, y = 25))
        assertTrue(backdrop.objects.isObjectAt(x = 40, y = 40))
        assertEquals(0f, backdrop.objects.valueAt(x = 10, y = 10))
    }

    @Test
    fun gradientBackdropIsErased() {
        val backdrop = backdropOf { x, y ->
            if (x in 40..59 && y in 40..59) Black else argb(
                red = 255 - x,
                green = 180 + y / 2,
                blue = 220
            )
        }

        assertEquals(BackdropKind.Gradient, backdrop.kind)
        assertEquals(
            PixelRect(left = 40, top = 40, right = 60, bottom = 60),
            backdrop.objects.objectBounds(),
        )
    }

    @Test
    fun objectTouchingTheBorderDoesNotHideSolidBackdrop() {
        val backdrop = backdropOf { x, y -> if (x in 40..42 && y < 50) Black else White }

        assertEquals(BackdropKind.Solid, backdrop.kind)
        assertTrue(backdrop.objects.isObjectAt(x = 41, y = 0))
    }

    @Test
    fun patternIsComplex() {
        val backdrop = backdropOf { x, y -> if ((x / 10 + y / 10) % 2 == 0) White else Black }

        assertEquals(BackdropKind.Complex, backdrop.kind)
    }

    @Test
    fun transparentBackdropKeepsTranslucentPixels() {
        val backdrop = backdropOf { x, _ -> if (x < 50) 0 else 0x40FF0000 }

        assertEquals(BackdropKind.Transparent, backdrop.kind)
        assertEquals(0f, backdrop.objects.valueAt(x = 10, y = 10))
        assertEquals(1f, backdrop.objects.valueAt(x = 80, y = 10))
    }

    @Test
    fun roundedCornersAreNotTransparentBackdrop() {
        val backdrop = backdropOf { x, y -> if (x < 5 && y < 5) 0 else White }

        assertEquals(BackdropKind.Solid, backdrop.kind)
    }

    private fun backdropOf(pixelAt: (x: Int, y: Int) -> Int): Backdrop = analyzeBackdrop(
        pixels = IntArray(size = Side * Side) { pixelAt(it % Side, it / Side) },
        width = Side,
        height = Side,
    )

    private fun Mask.valueAt(x: Int, y: Int): Float = values[y * width + x]

    private fun Mask.isObjectAt(x: Int, y: Int): Boolean = valueAt(x = x, y = y) >= ObjectThreshold

    private fun argb(red: Int, green: Int, blue: Int): Int =
        (0xFF shl 24) or (red shl 16) or (green shl 8) or blue

    private companion object {
        const val Side = 100
        const val White = 0xFFFFFFFF.toInt()
        const val Black = 0xFF000000.toInt()
    }
}
