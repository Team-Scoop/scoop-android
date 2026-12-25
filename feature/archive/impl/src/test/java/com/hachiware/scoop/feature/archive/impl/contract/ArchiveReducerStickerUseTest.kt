package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArchiveReducerStickerUseTest {
    private val reducer = ArchiveReducer()
    private val preparing = ArchiveUiState().reduce(event = useClicked(key = "1"))

    @Test
    fun repeatedClickKeepsFirstRequest() {
        val state = preparing.reduce(event = useClicked(key = "2"))

        assertEquals(preparing, state)
        assertFalse(state.canUseStickers)
    }

    @Test
    fun closingPreviewOrDetailCancelsPreparation() {
        listOf(ArchiveEvent.PreviewDismissed, ArchiveEvent.TemplateDetailClosed).forEach { event ->
            assertEquals(ArchiveStickerUse.Idle, preparing.reduce(event = event).stickerUse)
        }
    }

    @Test
    fun clickIsBlockedUntilPhotoPickerCloses() {
        val picking = preparing
            .reduce(event = ArchiveEvent.StickersPrepared)
            .reduce(event = ArchiveEvent.PreviewDismissed)
            .reduce(event = useClicked(key = "2"))

        assertEquals(ArchiveStickerUse.PickingPhoto, picking.stickerUse)
        assertTrue(picking.reduce(event = ArchiveEvent.PhotoPickerClosed).canUseStickers)
    }

    @Test
    fun failedPreparationCanBeRetried() {
        val failed = preparing.reduce(event = ArchiveEvent.StickerPreparationFailed)
        val retried = failed.reduce(event = useClicked(key = "1"))

        assertEquals(ArchiveStickerUse.Failed, failed.stickerUse)
        assertEquals(preparing, retried)
        assertEquals(preparing, retried.reduce(event = ArchiveEvent.StickerFailureExpired))
    }

    private fun useClicked(key: String): ArchiveEvent = ArchiveEvent.StickerUseClicked(
        stickers = listOf(
            element = ArchiveStickerItem(
                key = key,
                imageModel = "",
                contentDescription = ""
            )
        ),
    )

    private fun ArchiveUiState.reduce(event: ArchiveEvent): ArchiveUiState =
        reducer.reduce(currentState = this, event = event).newState
}
