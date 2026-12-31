package com.hachiware.scoop.feature.intake.impl.segmentation

import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.zip.CRC32

private const val Side = 768

/** 기대값은 MediaPipe와 같은 규칙으로 OpenCV 5.1이 그린 그림의 픽셀 수와 CRC32다. */
class StrokeTest {
    private val path = listOf(0.1f to 0.2f, 0.7f to 0.35f, 0.3f to 0.8f, 0.32f to 0.81f)

    @Test
    fun tapIsDrawnAsSmallCircle() {
        val image = draw(Brush.Include to listOf(0.5f to 0.25f))

        assertRaster(count = 13, checksum = 0x4bacb894, raster = image.include)
        assertRaster(count = 0, checksum = 0x8afaee49, raster = image.exclude)
        assertRaster(count = 0, checksum = 0x8afaee49, raster = image.lasso)
    }

    @Test
    fun pathMatchesOpenCvLines() {
        val image = draw(Brush.Include to path)

        assertRaster(count = 2884, checksum = 0x826183bd, raster = image.include)
    }

    @Test
    fun pathTouchingBorderMatchesOpenCvLines() {
        val image = draw(Brush.Include to listOf(1f to 0.3f, 0f to 0.9f, 1f to 1f))

        assertRaster(count = 5073, checksum = 0x09d7c3f9, raster = image.include)
    }

    @Test
    fun laterStrokeErasesOppositeStroke() {
        val image = draw(
            Brush.Include to path,
            Brush.Exclude to listOf(0.4f to 0.27f, 0.5f to 0.6f),
            Brush.Include to listOf(0.45f to 0.45f),
        )

        assertRaster(count = 2746, checksum = 0xf1041b4c, raster = image.include)
        assertRaster(count = 660, checksum = 0xe6e9b5ea, raster = image.exclude)
    }

    @Test
    fun lassoFillsItsBounds() {
        val image = draw(Brush.Lasso to listOf(0.2f to 0.3f, 0.8f to 0.1f, 0.5f to 0.9f))

        assertRaster(count = 284592, checksum = 0x14566568, raster = image.lasso)
        assertRaster(count = 0, checksum = 0x8afaee49, raster = image.include)
    }

    @Test
    fun resizeSquareInterpolatesBetweenPixelCenters() {
        val resized = resizeSquare(
            values = floatArrayOf(0f, 1f, 0f, 1f),
            side = 2,
            width = 4,
            height = 2,
        )

        assertEquals(listOf(0f, 0.25f, 0.75f, 1f, 0f, 0.25f, 0.75f, 1f), resized.toList())
    }

    private fun draw(vararg strokes: Pair<Brush, List<Pair<Float, Float>>>): StrokeImage =
        drawStrokes(
            strokes = strokes.map { (brush, points) ->
                Stroke(brush = brush, points = points.map { (x, y) -> ImagePoint(x = x, y = y) })
            },
            size = Side,
        )

    private fun assertRaster(count: Int, checksum: Long, raster: StrokeRaster) {
        val bytes = ByteArray(size = Side * Side) { index ->
            if (raster[index % Side, index / Side]) 1 else 0
        }
        assertEquals(count, bytes.count { it == 1.toByte() })
        assertEquals(checksum, CRC32().apply { update(bytes) }.value)
    }
}
