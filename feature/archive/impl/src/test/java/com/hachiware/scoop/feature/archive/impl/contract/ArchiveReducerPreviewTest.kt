package com.hachiware.scoop.feature.archive.impl.contract

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArchiveReducerPreviewTest {
    private val reducer = ArchiveReducer()

    @Test
    fun clickingStickerOpensPreview() {
        val state = ArchiveUiState().reduce(
            event = ArchiveEvent.ItemClicked(
                list = ArchiveList.SavedSticker,
                key = "1"
            )
        )

        assertEquals("1", state.previewKey)
    }

    @Test
    fun clickingStickerInSelectionModeOnlyTogglesSelection() {
        val state = ArchiveUiState()
            .reduce(
                event = ArchiveEvent.ItemLongClicked(
                    list = ArchiveList.SavedSticker,
                    key = "1"
                )
            )
            .reduce(event = ArchiveEvent.ItemClicked(list = ArchiveList.SavedSticker, key = "2"))

        assertEquals(setOf("1", "2"), state.selectedKeys)
        assertNull(state.previewKey)
    }

    @Test
    fun clickingTemplateDoesNotOpenPreview() {
        val state = ArchiveUiState(selectedTab = ArchiveTab.Template)
            .reduce(event = ArchiveEvent.ItemClicked(list = ArchiveList.Template, key = "1"))

        assertNull(state.previewKey)
    }

    @Test
    fun dismissingClosesPreview() {
        val state = ArchiveUiState()
            .reduce(event = ArchiveEvent.ItemClicked(list = ArchiveList.SavedSticker, key = "1"))
            .reduce(event = ArchiveEvent.PreviewDismissed)

        assertNull(state.previewKey)
    }

    @Test
    fun copiedNoticeIsShownOnlyWhilePreviewIsOpen() {
        val result = reducer.reduce(
            currentState = ArchiveUiState(previewKey = "1"),
            event = ArchiveEvent.StickerCopied,
        )
        val copied = result.newState

        assertEquals(listOf(element = ArchiveSideEffect.ScheduleCopiedToastExpiry), result.sideEffects)
        assertEquals(true, copied.isStickerCopied)
        assertEquals(false, copied.reduce(event = ArchiveEvent.StickerCopiedToastExpired).isStickerCopied)
        assertEquals(false, copied.reduce(event = ArchiveEvent.PreviewDismissed).isStickerCopied)
        assertEquals(false, ArchiveUiState().reduce(event = ArchiveEvent.StickerCopied).isStickerCopied)
    }

    private fun ArchiveUiState.reduce(event: ArchiveEvent): ArchiveUiState =
        reducer.reduce(currentState = this, event = event).newState
}
