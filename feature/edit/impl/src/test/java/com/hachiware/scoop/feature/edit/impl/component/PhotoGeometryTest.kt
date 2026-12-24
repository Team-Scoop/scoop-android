package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntSize
import com.hachiware.scoop.domain.edit.model.StickerTransform
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoGeometryTest {
    private fun fitted(aspectRatio: Float): Size =
        fittedPhotoSize(aspectRatio = aspectRatio, canvasWidth = 900f, canvasHeight = 1600f)

    @Test
    fun wideFitsWidthAndTallFitsHeight() {
        assertEquals(Size(width = 900f, height = 450f), fitted(aspectRatio = 2f))
        assertEquals(Size(width = 900f, height = 1600f), fitted(aspectRatio = 9f / 16f))
        assertEquals(Size(width = 400f, height = 1600f), fitted(aspectRatio = 0.25f))
    }

    @Test
    fun emptyCanvasFitsToZero() {
        // 비율을 알기 전에는 캔버스 비율을 쓰므로 크기가 0이면 NaN이 들어온다.
        assertEquals(
            Size.Zero,
            fittedPhotoSize(aspectRatio = Float.NaN, canvasWidth = 0f, canvasHeight = 0f)
        )
        assertEquals(
            Size.Zero,
            fittedPhotoSize(aspectRatio = 1.5f, canvasWidth = 0f, canvasHeight = 0f)
        )
        assertEquals(
            Size.Zero,
            fittedPhotoSize(aspectRatio = 0f, canvasWidth = 0f, canvasHeight = 1f)
        )
    }

    @Test
    fun transformKeepsPivotInPlace() {
        val pivot = Offset(x = 100f, y = 200f)
        assertOffset(
            expected = pivot,
            actual = pivot.transformedAround(pivot = pivot, zoom = 3f, rotationDegrees = 70f)
        )
        assertOffset(
            expected = Offset(x = 700f, y = 200f),
            actual = Offset(x = 300f, y = 200f).transformedAround(
                pivot = pivot,
                zoom = 3f,
                rotationDegrees = 0f
            ),
        )
        // 화면 좌표에서는 시계 방향이 양수다.
        assertOffset(
            expected = Offset(x = 100f, y = 600f),
            actual = Offset(x = 300f, y = 200f).transformedAround(
                pivot = pivot,
                zoom = 2f,
                rotationDegrees = 90f
            ),
        )
    }

    private fun canvas(maxWidth: Int, maxHeight: Int): IntSize = filledCanvasSize(
        maxWidth = maxWidth,
        maxHeight = maxHeight,
        aspectRatio = 9f / 16f,
        gapTolerancePx = 3f,
    )

    @Test
    fun canvasFillsWidthOrHeight() {
        assertEquals(
            IntSize(width = 1080, height = 1920),
            canvas(maxWidth = 1080, maxHeight = 2015)
        )
        assertEquals(IntSize(width = 900, height = 1600), canvas(maxWidth = 1080, maxHeight = 1600))
    }

    @Test
    fun canvasCoversGapThatLooksLikeLine() {
        assertEquals(
            IntSize(width = 1440, height = 2558),
            canvas(maxWidth = 1440, maxHeight = 2558)
        )
        assertEquals(
            IntSize(width = 1080, height = 1922),
            canvas(maxWidth = 1080, maxHeight = 1922)
        )
        assertEquals(
            IntSize(width = 1080, height = 1920),
            canvas(maxWidth = 1080, maxHeight = 1930)
        )
    }

    private fun overflows(
        centerX: Float = 0.5f,
        centerY: Float = 0.5f,
        scale: Float = 1f,
        rotationDegrees: Float = 0f,
        aspectRatio: Float = 1.5f,
    ): Boolean = StickerTransform(
        centerX = centerX,
        centerY = centerY,
        scale = scale,
        rotationDegrees = rotationDegrees,
    ).photoOverflows(
        fitted = fitted(aspectRatio = aspectRatio),
        area = IntSize(width = 900, height = 1600),
        tolerancePx = 10f,
    )

    @Test
    fun fittedPhotoDoesNotOverflow() {
        assertFalse(overflows())
        assertFalse(overflows(aspectRatio = 9f / 16f))
        assertFalse(overflows(aspectRatio = 0.25f))
    }

    @Test
    fun photoOverflowsAtAnyEdgePastTolerance() {
        assertFalse(overflows(centerX = 0.51f))
        assertTrue(overflows(centerX = 0.52f))
        assertTrue(overflows(centerX = 0.48f))
        assertTrue(overflows(centerY = 0.1f))
        assertTrue(overflows(centerY = 0.9f))
        assertTrue(overflows(scale = 1.1f))
    }

    @Test
    fun rotatedPhotoOverflowsByItsRotatedBounds() {
        assertFalse(overflows(rotationDegrees = 90f))
        assertTrue(overflows(rotationDegrees = 90f, aspectRatio = 9f / 16f))
        assertTrue(overflows(rotationDegrees = 45f))
    }

    private fun kept(
        x: Float,
        y: Float,
        scale: Float,
        rotationDegrees: Float = 0f,
        fitted: Size = Size(width = 900f, height = 600f),
    ): Offset = photoCenterKeptIn(
        area = Rect(left = 0f, top = 0f, right = 900f, bottom = 1600f),
        center = Offset(x = x, y = y),
        fitted = fitted,
        scale = scale,
        rotationDegrees = rotationDegrees,
    )

    private fun assertOffset(expected: Offset, actual: Offset) {
        assertEquals(expected.x, actual.x, 0.1f)
        assertEquals(expected.y, actual.y, 0.1f)
    }

    @Test
    fun centerStaysInAreaWhenNotEnlarged() {
        assertOffset(
            expected = Offset(x = 0f, y = 1600f),
            actual = kept(x = -500f, y = 5000f, scale = 1f)
        )
        assertOffset(
            expected = Offset(x = 900f, y = 0f),
            actual = kept(x = 950f, y = -10f, scale = 0.5f)
        )
        assertOffset(
            expected = Offset(x = 100f, y = 200f),
            actual = kept(x = 100f, y = 200f, scale = 1f)
        )
    }

    private fun assertKeptInCanvas(expected: Offset, centerX: Float, centerY: Float) {
        val moved =
            StickerTransform(centerX = centerX, centerY = centerY, scale = 1f, rotationDegrees = 0f)
                .photoKeptInCanvas(
                    fitted = fitted(aspectRatio = 1.5f),
                    canvasSize = IntSize(width = 900, height = 1600),
                )
        assertEquals(expected.x, moved.centerX, 0.001f)
        assertEquals(expected.y, moved.centerY, 0.001f)
    }

    @Test
    fun photoCenterStaysInCanvas() {
        assertKeptInCanvas(expected = Offset(x = 1f, y = 0f), centerX = 3f, centerY = -2f)
        assertKeptInCanvas(expected = Offset(x = 0.2f, y = 0.9f), centerX = 0.2f, centerY = 0.9f)
    }

    @Test
    fun enlargedPhotoKeepsSameVisibleStripAtEveryEdge() {
        listOf(2f, 3f, 10f).forEach { scale ->
            val top = kept(x = 450f, y = -100_000f, scale = scale)
            assertEquals(300f, top.y + 600f * scale / 2f, 0.1f)
            val bottom = kept(x = 450f, y = 100_000f, scale = scale)
            assertEquals(1300f, bottom.y - 600f * scale / 2f, 0.1f)
            val left = kept(x = -100_000f, y = 800f, scale = scale)
            assertEquals(450f, left.x + 900f * scale / 2f, 0.1f)
        }
    }

    @Test
    fun zoomingOutPullsPhotoBack() {
        val far = kept(x = 450f, y = -100_000f, scale = 5f)
        assertOffset(expected = far, actual = kept(x = far.x, y = far.y, scale = 5f))
        assertOffset(
            expected = Offset(x = 450f, y = 0f),
            actual = kept(x = far.x, y = far.y, scale = 1f)
        )
    }

    @Test
    fun rotatedPhotoUsesItsRotatedEdges() {
        // 90도 돌리면 가로 폭 900이 세로로 놓인다.
        val turned = kept(x = 450f, y = -100_000f, scale = 3f, rotationDegrees = 90f)
        assertOffset(expected = Offset(x = 450f, y = -900f), actual = turned)

        // 45도 돌린 사진은 꼭짓점이 아니라 변이 캔버스 모서리에 닿는 곳까지만 간다.
        val square = Size(width = 600f, height = 600f)
        val corner =
            kept(x = -2000f, y = -2000f, scale = 3f, rotationDegrees = 45f, fitted = square)
        assertOffset(expected = Offset(x = -424.26f, y = -424.26f), actual = corner)
    }

    @Test
    fun crossingPhotoIsNotMovedEvenWhenNoCornerIsInside() {
        val band = Size(width = 900f, height = 100f)
        val center = Offset(x = 450f, y = 800f)
        assertOffset(
            expected = center,
            actual = kept(
                x = center.x,
                y = center.y,
                scale = 5f,
                rotationDegrees = 30f,
                fitted = band
            ),
        )
    }
}
