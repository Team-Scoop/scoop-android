package com.hachiware.scoop.feature.archive.impl.contract

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArchiveReducerPreviewTest {
    private val reducer = ArchiveReducer()

    @Test
    fun clickingStickerOpensPreview() {
        val state = ArchiveUiState().reduce(ArchiveEvent.ItemClicked(key = "1"))

        assertEquals("1", state.previewKey)
    }

    @Test
    fun clickingStickerInSelectionModeOnlyTogglesSelection() {
        val state = ArchiveUiState()
            .reduce(ArchiveEvent.ItemLongClicked(key = "1"))
            .reduce(ArchiveEvent.ItemClicked(key = "2"))

        assertEquals(setOf("1", "2"), state.selectedKeys)
        assertNull(state.previewKey)
    }

    @Test
    fun clickingTemplateDoesNotOpenPreview() {
        val state = ArchiveUiState(selectedTab = ArchiveTab.Template)
            .reduce(ArchiveEvent.ItemClicked(key = "1"))

        assertNull(state.previewKey)
    }

    @Test
    fun dismissingClosesPreview() {
        val state = ArchiveUiState()
            .reduce(ArchiveEvent.ItemClicked(key = "1"))
            .reduce(ArchiveEvent.PreviewDismissed)

        assertNull(state.previewKey)
    }

    private fun ArchiveUiState.reduce(event: ArchiveEvent): ArchiveUiState =
        reducer.reduce(currentState = this, event = event).newState
}
