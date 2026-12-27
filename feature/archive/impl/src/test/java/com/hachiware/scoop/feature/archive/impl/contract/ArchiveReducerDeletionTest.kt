package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.domain.sticker.model.SavedSticker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArchiveReducerDeletionTest {
    private val reducer = ArchiveReducer()

    private val loaded = ArchiveUiState(
        savedStickers = listOf(sticker(id = 1L), sticker(id = 2L), sticker(id = 3L)),
    )

    @Test
    fun deletingSavedStickerSkipsConfirmationAndKeepsDeletedCount() {
        val state = loaded.delete(key = "1", deletionId = 1)

        assertEquals(listOf("2", "3"), state.visibleKeys)
        assertEquals(false, state.isDeleteConfirmVisible)
        assertEquals(false, state.isSelectionMode)
        assertEquals(1, state.lastDeletedCount)
    }

    @Test
    fun undoRestoresPendingDeletion() {
        val state = loaded.delete(key = "1", deletionId = 1)
            .reduce(event = ArchiveEvent.DeleteUndone)

        assertEquals(listOf("1", "2", "3"), state.visibleKeys)
        assertNull(state.pendingDeletion)
    }

    @Test
    fun expiredDeletionStaysDeletedAfterUndo() {
        val state = loaded.delete(key = "1", deletionId = 1)
            .reduce(event = ArchiveEvent.DeletionExpired(deletionId = 1))
            .reduce(event = ArchiveEvent.DeleteUndone)

        assertEquals(listOf("2", "3"), state.visibleKeys)
        assertNull(state.pendingDeletion)
    }

    @Test
    fun nextDeletionCommitsPreviousOne() {
        val state = loaded.delete(key = "1", deletionId = 1)
            .delete(key = "2", deletionId = 2)
            .reduce(event = ArchiveEvent.DeletionExpired(deletionId = 1))
            .reduce(event = ArchiveEvent.DeleteUndone)

        assertEquals(listOf("2", "3"), state.visibleKeys)
    }

    @Test
    fun failedRemovalRestoresOnlyThatDeletion() {
        val state = loaded.delete(key = "1", deletionId = 1)
            .delete(key = "2", deletionId = 2)
            .reduce(
                event = ArchiveEvent.DeletionFailed(
                    list = ArchiveList.SavedSticker,
                    keys = setOf(element = "1"),
                ),
            )

        assertEquals(listOf("1", "3"), state.visibleKeys)
    }

    @Test
    fun syncedDeletionIgnoresEarlierResponseButShowsStickerSavedAgain() {
        val synced = loaded.delete(key = "1", deletionId = 1)
            .reduce(event = ArchiveEvent.DeletionExpired(deletionId = 1))
            .reduce(
                event = ArchiveEvent.DeletionSynced(list = ArchiveList.SavedSticker, keys = setOf(element = "1")),
            )
        val stale = ArchiveEvent.SavedStickersLoaded(
            stickers = loaded.savedStickers,
            query = loaded.savedStickersQuery,
        )
        val reloaded = synced.reduce(event = stale.copy(query = synced.savedStickersQuery))

        assertEquals(synced, synced.reduce(event = stale))
        assertEquals(loaded.templatesQuery, synced.templatesQuery)
        assertEquals(listOf("2", "3"), synced.visibleKeys)
        assertEquals(listOf("1", "2", "3"), reloaded.visibleKeys)
    }

    @Test
    fun reloadDropsMissingStickersFromSelectionAndPreview() {
        val reload = ArchiveEvent.SavedStickersLoaded(
            stickers = listOf(element = sticker(id = 2L)),
            query = loaded.savedStickersQuery,
        )
        val selected = loaded
            .reduce(event = ArchiveEvent.ItemLongClicked(list = ArchiveList.SavedSticker, key = "1"))
            .reduce(event = ArchiveEvent.ItemClicked(list = ArchiveList.SavedSticker, key = "2"))

        assertEquals(setOf(element = "2"), selected.reduce(event = reload).selectedKeys)
        assertNull(loaded.copy(previewKey = "1").reduce(event = reload).previewKey)
        assertEquals(true, loaded.reduce(event = reload).isSavedStickersLoaded)
    }

    @Test
    fun longClickResetsDeletedCount() {
        val state = loaded.delete(key = "1", deletionId = 1)
            .reduce(
                event = ArchiveEvent.ItemLongClicked(
                    list = ArchiveList.SavedSticker,
                    key = "2"
                )
            )

        assertEquals(0, state.lastDeletedCount)
    }

    @Test
    fun filterClickDuringSelectionIsIgnored() {
        val selecting = loaded.reduce(
            event = ArchiveEvent.ItemLongClicked(list = ArchiveList.SavedSticker, key = "1"),
        )

        assertEquals(
            selecting,
            selecting.reduce(event = ArchiveEvent.StickerFilterClicked(filter = ArchiveStickerFilter.Mine)),
        )
    }

    @Test
    fun selectAllAfterSelectionEndsIsIgnored() {
        assertEquals(loaded, loaded.reduce(event = ArchiveEvent.SelectAllClicked))
    }

    private fun ArchiveUiState.delete(key: String, deletionId: Int): ArchiveUiState =
        reduce(event = ArchiveEvent.ItemLongClicked(list = ArchiveList.SavedSticker, key = key))
            .reduce(event = ArchiveEvent.DeleteClicked(deletionId = deletionId))

    private fun ArchiveUiState.reduce(event: ArchiveEvent): ArchiveUiState =
        reducer.reduce(currentState = this, event = event).newState

    private fun sticker(id: Long): SavedSticker =
        SavedSticker(id = id, name = "sticker", firstMood = "TRENDING", secondMood = "MEME", imageUrl = "")
}
