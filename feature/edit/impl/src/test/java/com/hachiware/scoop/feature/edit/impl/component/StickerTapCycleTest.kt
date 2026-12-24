package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StickerTapCycleTest {
    private val cycle = StickerTapCycle(radiusPx = 24f)
    private val position = Offset(x = 100f, y = 100f)

    /** 4번이 맨 위이고, 2번은 누른 자리에 없다. */
    private fun start() = cycle.start(
        position = position,
        touchedId = 4L,
        overlappedIds = listOf(elements = arrayOf(4L, 3L, 1L)),
    )

    private fun continued(
        position: Offset = this.position,
        touchedId: Long = 4L,
        selectedId: Long? = 4L,
    ): Long? = cycle.continuedId(
        position = position,
        touchedId = touchedId,
        selectedId = selectedId,
    )

    @Test
    fun cyclesFromTopToBottomAndBackToTop() {
        start()

        assertEquals(4L, continued())
        assertEquals(3L, cycle.next())
        assertEquals(3L, continued(selectedId = 3L))
        assertEquals(1L, cycle.next())
        assertEquals(4L, cycle.next())
    }

    @Test
    fun stickerTouchedOutsideItsAreaIsIncluded() {
        cycle.start(position = position, touchedId = 4L, overlappedIds = listOf(element = 1L))

        assertEquals(1L, cycle.next())
        assertEquals(4L, cycle.next())
    }

    @Test
    fun cycleStartedFromMiddleStickerContinuesDownward() {
        cycle.start(
            position = position,
            touchedId = 3L,
            overlappedIds = listOf(elements = arrayOf(4L, 3L, 1L))
        )

        assertEquals(1L, cycle.next())
        assertEquals(4L, cycle.next())
        assertEquals(3L, cycle.next())
    }

    @Test
    fun tapFarFromFirstTapDoesNotContinue() {
        start()

        assertEquals(4L, continued(position = position + Offset(x = 24f, y = 0f)))
        assertNull(continued(position = position + Offset(x = 25f, y = 0f)))
    }

    @Test
    fun nearbyTapOnNonOverlappingStickerDoesNotContinue() {
        start()

        assertNull(continued(touchedId = 2L))
    }

    @Test
    fun selectionChangeStopsCycle() {
        start()

        assertNull(continued(selectedId = null))
        assertNull(continued(selectedId = 1L))
    }

    @Test
    fun singleStickerDoesNotCycle() {
        cycle.start(position = position, touchedId = 4L, overlappedIds = emptyList())

        assertNull(continued())
    }
}
