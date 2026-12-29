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
}
