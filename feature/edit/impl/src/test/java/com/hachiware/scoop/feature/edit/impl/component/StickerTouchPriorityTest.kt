package com.hachiware.scoop.feature.edit.impl.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StickerTouchPriorityTest {
    private val priority = StickerTouchPriority().apply {
        prefer(id = 2L, overlappedIds = listOf(elements = arrayOf(3L, 2L, 1L)))
    }

    @Test
    fun cycledStickerIsPreferredOverOverlappedStickers() {
        assertEquals(2L, priority.preferredOver(touchedId = 3L, selectedId = 2L))
    }

    @Test
    fun stickerOutsideCycleKeepsItsTouch() {
        assertNull(priority.preferredOver(touchedId = 4L, selectedId = 2L))
    }

    @Test
    fun preferredStickerKeepsItsOwnTouch() {
        assertNull(priority.preferredOver(touchedId = 2L, selectedId = 2L))
    }

    @Test
    fun priorityRemainsWhileSelectionIsKept() {
        priority.onSelectionChange(selectedId = 2L)

        assertEquals(2L, priority.preferredOver(touchedId = 3L, selectedId = 2L))
    }

    @Test
    fun priorityDoesNotReturnWhenStickerIsSelectedAgain() {
        priority.onSelectionChange(selectedId = null)
        priority.onSelectionChange(selectedId = 2L)

        assertNull(priority.preferredOver(touchedId = 3L, selectedId = 2L))
    }
}
