package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.domain.sticker.model.Usage
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArchiveReducerStickerUseTest {
    private val reducer = ArchiveReducer()
    private val preparing = ArchiveUiState().reduce(event = useClicked(key = "1"))

    @Test
    fun repeatedClickKeepsFirstRequest() {
        val state = preparing.reduce(event = useClicked(key = "2"))

        assertEquals(preparing, state)
        assertEquals(
            Usage.CatalogSticker(stickerId = 1L),
            (state.stickerUse as ArchiveStickerUse.Preparing).usage,
        )
        assertFalse(state.canUseStickers)
    }

    @Test
    fun closingPreviewOrDetailCancelsPreparation() {
        listOf(ArchiveEvent.PreviewDismissed, ArchiveEvent.TemplateDetailClosed).forEach { event ->
            assertEquals(ArchiveStickerUse.Idle, preparing.reduce(event = event).stickerUse)
        }
    }

    @Test
    fun missingPreviewCancelsPreparationAndClearsCopyToast() {
        val preview = preparing.copy(previewKey = "1", isStickerCopied = true)
        val state = preview.reduce(
            event = ArchiveEvent.SavedStickersLoaded(stickers = emptyList(), query = preview.savedStickersQuery),
        )

        assertNull(state.previewKey)
        assertFalse(state.isStickerCopied)
        assertEquals(ArchiveStickerUse.Idle, state.stickerUse)
    }

    @Test
    fun missingTemplateCancelsPreparationButKeepsOpenPhotoPicker() {
        val detail = preparing.copy(selectedTab = ArchiveTab.Template, openTemplateKey = "1")
        val reload = ArchiveEvent.TemplatesLoaded(templates = emptyList(), query = detail.templatesQuery)
        val picking = detail.reduce(event = ArchiveEvent.StickersPrepared)

        assertEquals(ArchiveStickerUse.Idle, detail.reduce(event = reload).stickerUse)
        assertEquals(ArchiveStickerUse.PickingPhoto, picking.reduce(event = reload).stickerUse)
    }

    @Test
    fun unrelatedReloadKeepsPreparation() {
        val preview = preparing.copy(previewKey = "1")
        val reload = ArchiveEvent.TemplatesLoaded(templates = emptyList(), query = preview.templatesQuery)

        assertEquals(preview.stickerUse, preview.reduce(event = reload).stickerUse)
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
        val result = reducer.reduce(currentState = preparing, event = ArchiveEvent.StickerPreparationFailed)
        val failed = result.newState
        val retried = failed.reduce(event = useClicked(key = "1"))

        assertEquals(listOf(element = ArchiveSideEffect.ScheduleStickerFailureExpiry), result.sideEffects)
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
        usage = Usage.CatalogSticker(stickerId = key.toLong()),
    )

    private fun ArchiveUiState.reduce(event: ArchiveEvent): ArchiveUiState =
        reducer.reduce(currentState = this, event = event).newState
}
