package com.hachiware.scoop.feature.edit.impl.sticker

import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.domain.template.model.TemplateStickerPlacement
import org.junit.Assert.assertEquals
import org.junit.Test

class TemplateStickersTest {
    @Test
    fun scaleUsesLongerSideOverExportWidth() {
        val placement = TemplateStickerPlacement(
            imageUrl = "https://example.com/1.png",
            size = 0.5f,
            centerX = 0.25f,
            centerY = 0.75f,
            rotationDegrees = 15f,
        )

        assertEquals(
            StickerTransform(centerX = 0.25f, centerY = 0.75f, scale = 0.25f, rotationDegrees = 15f),
            placement.toStickerTransform(imageWidth = 270, imageHeight = 540),
        )
    }

    @Test
    fun rotatingOutOfRangeStickerKeepsItsScale() {
        listOf(0.069f, 4f).forEach { scale ->
            val rotated = StickerTransform(centerX = 0.5f, centerY = 0.5f, scale = scale, rotationDegrees = 0f)
                .transformed(panX = 0f, panY = 0f, zoom = 1f, rotationDelta = 10f)

            assertEquals(scale, rotated.scale, 0f)
        }
    }

    @Test
    fun scaleStaysWithinGestureLimits() {
        val sticker = StickerTransform(centerX = 0.5f, centerY = 0.5f, scale = 0.3f, rotationDegrees = 0f)

        assertEquals(
            StickerTransform.MinStickerScale,
            sticker.transformed(panX = 0f, panY = 0f, zoom = 0.01f, rotationDelta = 0f).scale,
            0f,
        )
        assertEquals(
            StickerTransform.MaxStickerScale,
            sticker.transformed(panX = 0f, panY = 0f, zoom = 100f, rotationDelta = 0f).scale,
            0f,
        )
    }
}
