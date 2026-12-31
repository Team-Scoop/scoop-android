package com.hachiware.scoop.feature.intake.impl.segmentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val ModelSide = 768
private const val PositionsPerPixel = 32

class SegmentationModelTest {
    @Test
    fun samplePositionStaysInsideSmallImages() {
        for (length in 1..64) {
            val last = (length - 1) * PositionsPerPixel
            for (index in 0 until ModelSide) {
                val position = samplePosition(index = index, length = length)
                assertTrue("length=$length index=$index", position in 0..last)
            }
        }
    }

    @Test
    fun samplePositionKeepsEveryPixelAtModelSize() {
        for (index in 0 until ModelSide) {
            assertEquals(
                index * PositionsPerPixel,
                samplePosition(index = index, length = ModelSide),
            )
        }
    }
}
