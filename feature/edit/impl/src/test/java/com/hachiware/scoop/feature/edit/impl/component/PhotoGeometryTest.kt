package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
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
}
