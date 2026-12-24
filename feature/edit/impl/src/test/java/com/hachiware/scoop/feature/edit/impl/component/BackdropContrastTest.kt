package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.feature.edit.impl.export.ImageLuminance
import com.hachiware.scoop.feature.edit.impl.export.imageLuminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackdropContrastTest {
    private val statusBar = Rect(left = 0f, top = 0f, right = 900f, bottom = 100f)
    private val button = Rect(left = 40f, top = 140f, right = 100f, bottom = 200f)
    private val whitePhoto = ImageLuminance(columns = 1, rows = 1, values = floatArrayOf(1f))

    private fun backdrop(
        photoLuminance: ImageLuminance = whitePhoto,
        fitted: Size = Size(width = 900f, height = 1600f),
        centerY: Float = 0.5f,
        scale: Float = 1f,
        rotationDegrees: Float = 0f,
        outsideDim: Float = 0f,
        stickers: List<PlacedImage> = emptyList(),
    ) = Backdrop(
        canvas = Rect(left = 0f, top = 100f, right = 900f, bottom = 1700f),
        gradientTop = 0.05f,
        gradientBottom = 0.2f,
        images = stickers + PlacedImage(
            transform = StickerTransform(
                centerX = 0.5f,
                centerY = centerY,
                scale = scale,
                rotationDegrees = rotationDegrees,
            ),
            fitted = fitted,
            luminance = photoLuminance,
        ),
        outsideDim = outsideDim,
    )

    @Test
    fun landscapePhotoLeavesGradientBehindButton() {
        val luminance =
            backdrop(fitted = Size(width = 900f, height = 500f)).averageLuminance(region = button)

        assertTrue(luminance < 0.07f)
        assertFalse(needsDarkContent(luminance = luminance, wasDark = true))
    }

    @Test
    fun statusBarAndButtonAreJudgedSeparately() {
        val backdrop = backdrop()

        assertEquals(0.05f, backdrop.averageLuminance(region = statusBar), 0.001f)
        assertEquals(1f, backdrop.averageLuminance(region = button), 0.001f)
    }

    @Test
    fun enlargedPhotoReachesStatusBarAndIsDimmedOutsideCanvas() {
        val bright = backdrop(scale = 1.5f).averageLuminance(region = statusBar)
        val dimmed = backdrop(scale = 1.5f, outsideDim = 0.4f).averageLuminance(region = statusBar)

        assertEquals(1f, bright, 0.001f)
        assertEquals(0.325f, dimmed, 0.001f)
        assertEquals(
            1f,
            backdrop(scale = 1.5f, outsideDim = 0.4f).averageLuminance(region = button),
            0.001f
        )
    }

    @Test
    fun readsPhotoAtRotatedPosition() {
        val topBright = ImageLuminance(columns = 1, rows = 2, values = floatArrayOf(1f, 0f))

        assertEquals(
            1f,
            backdrop(photoLuminance = topBright).averageLuminance(region = button),
            0.001f
        )
        assertEquals(
            0f,
            backdrop(
                photoLuminance = topBright,
                rotationDegrees = 180f
            ).averageLuminance(region = button),
            0.001f,
        )
    }

    @Test
    fun clockwiseRotationMovesPhotoLeftSideToTop() {
        val leftBright = ImageLuminance(columns = 2, rows = 1, values = floatArrayOf(1f, 0f))
        val square = Size(width = 1600f, height = 1600f)

        assertEquals(
            1f,
            backdrop(photoLuminance = leftBright, fitted = square, rotationDegrees = 90f)
                .averageLuminance(region = button),
            0.001f,
        )
    }

    @Test
    fun transparentPhotoShowsGradient() {
        val transparent = ImageLuminance(columns = 1, rows = 1, values = floatArrayOf(Float.NaN))

        assertTrue(backdrop(photoLuminance = transparent).averageLuminance(region = button) < 0.07f)
    }

    private fun stickerBehindButton(luminance: Float) = PlacedImage(
        transform = StickerTransform(
            centerX = 70f / 900f,
            centerY = 70f / 1600f,
            scale = 0.3f,
            rotationDegrees = 0f,
        ),
        fitted = Size(width = 900f, height = 900f),
        luminance = ImageLuminance(columns = 1, rows = 1, values = floatArrayOf(luminance)),
    )

    @Test
    fun topmostStickerCoversPhotoAndOtherStickers() {
        val dark = stickerBehindButton(luminance = 0f)
        val bright = stickerBehindButton(luminance = 0.8f)

        assertEquals(
            0f,
            backdrop(stickers = listOf(dark, bright)).averageLuminance(region = button),
            0.001f
        )
        assertEquals(
            0.8f,
            backdrop(stickers = listOf(bright, dark)).averageLuminance(region = button),
            0.001f
        )
    }

    @Test
    fun transparentPartOfStickerShowsPhoto() {
        val transparent = stickerBehindButton(luminance = Float.NaN)

        assertEquals(
            1f,
            backdrop(stickers = listOf(transparent)).averageLuminance(region = button),
            0.001f
        )
    }

    @Test
    fun imageLuminanceKeepsPositionAndTransparency() {
        val white = 0xFFFFFFFF.toInt()
        val black = 0xFF000000.toInt()
        // 위 절반은 흰색과 검은색, 아래 절반은 투명과 흰색이다.
        val luminance = imageLuminance(
            pixels = IntArray(size = 200 * 100) { index ->
                val isLeft = index % 200 < 100
                if (index / 200 < 50) {
                    if (isLeft) white else black
                } else {
                    if (isLeft) 0 else white
                }
            },
            width = 200,
            height = 100,
        )

        assertEquals(1f, luminance.at(x = 0.25f, y = 0.25f)!!, 0.001f)
        assertEquals(0f, luminance.at(x = 0.75f, y = 0.25f)!!, 0.001f)
        assertNull(luminance.at(x = 0.25f, y = 0.75f))
        assertEquals(1f, luminance.at(x = 0.75f, y = 0.75f)!!, 0.001f)
    }

    @Test
    fun keepsPreviousColorBetweenThresholds() {
        assertFalse(needsDarkContent(luminance = 0.25f, wasDark = false))
        assertTrue(needsDarkContent(luminance = 0.25f, wasDark = true))
        assertTrue(needsDarkContent(luminance = 0.31f, wasDark = false))
        assertFalse(needsDarkContent(luminance = 0.19f, wasDark = true))
    }
}
