package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.core.common.mvi.ReducerResult
import com.hachiware.scoop.domain.sticker.model.SavedSticker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArchiveReducerDeletionTest {
    private val reducer = ArchiveReducer()

    private val loaded = ArchiveUiState(
        savedStickers = listOf(sticker(id = 1L), sticker(id = 2L), sticker(id = 3L)),
    )

    @Test
    fun deletingSavedStickerSkipsConfirmationAndKeepsDeletedCount() {
        val state = loaded.delete(key = "1")

        assertEquals(listOf("2", "3"), state.visibleKeys)
        assertEquals(false, state.isDeleteConfirmVisible)
        assertEquals(false, state.isSelectionMode)
        assertEquals(1, state.lastDeletedCount)
    }

    @Test
    fun undoRestoresPendingDeletion() {
        val state = loaded.delete(key = "1")
            .reduce(event = ArchiveEvent.DeleteUndone)

        assertEquals(listOf("1", "2", "3"), state.visibleKeys)
        assertNull(state.pendingDeletion)
    }

    @Test
    fun expiredDeletionStaysDeletedAfterUndo() {
        val state = loaded.delete(key = "1")
            .reduce(event = ArchiveEvent.DeletionExpired(deletionId = 1))
            .reduce(event = ArchiveEvent.DeleteUndone)

        assertEquals(listOf("2", "3"), state.visibleKeys)
        assertNull(state.pendingDeletion)
    }

    @Test
    fun nextDeletionCommitsPreviousOne() {
        val state = loaded.delete(key = "1")
            .delete(key = "2")
            .reduce(event = ArchiveEvent.DeletionExpired(deletionId = 1))
            .reduce(event = ArchiveEvent.DeleteUndone)

        assertEquals(listOf("2", "3"), state.visibleKeys)
    }

    @Test
    fun acceptedUndoIsNeverRemovedEvenIfTimerExpiresLater() {
        val undone = loaded.delete(key = "1").resultOf(event = ArchiveEvent.DeleteUndone)
        val expired = undone.newState.resultOf(event = ArchiveEvent.DeletionExpired(deletionId = 1))

        assertTrue(undone.sideEffects.isEmpty())
        assertEquals(undone.newState, expired.newState)
        assertTrue(expired.sideEffects.isEmpty())
    }

    @Test
    fun expiredDeletionIsRemovedOnce() {
        val expired = loaded.delete(key = "1").resultOf(event = ArchiveEvent.DeletionExpired(deletionId = 1))
        val repeated = expired.newState.resultOf(event = ArchiveEvent.DeletionExpired(deletionId = 1))

        assertEquals(
            listOf(element = ArchiveSideEffect.RemoveFromArchive(deletion = deletion(id = 1, key = "1"))),
            expired.sideEffects,
        )
        assertTrue(repeated.sideEffects.isEmpty())
    }

    @Test
    fun nextDeletionRemovesPreviousOneAndIgnoresItsTimer() {
        val next = loaded.delete(key = "1").select(key = "2").resultOf(event = ArchiveEvent.DeleteClicked)
        val previousExpired = next.newState.resultOf(event = ArchiveEvent.DeletionExpired(deletionId = 1))

        assertEquals(
            listOf(
                ArchiveSideEffect.RemoveFromArchive(deletion = deletion(id = 1, key = "1")),
                ArchiveSideEffect.ScheduleRemoval(deletion = deletion(id = 2, key = "2")),
            ),
            next.sideEffects,
        )
        assertEquals(next.newState, previousExpired.newState)
        assertTrue(previousExpired.sideEffects.isEmpty())
    }

    @Test
    fun repeatedDeleteAndUndoClicksRunOnlyOnce() {
        val deleted = loaded.delete(key = "1")
        val undone = deleted.reduce(event = ArchiveEvent.DeleteUndone)

        assertEquals(deleted, deleted.reduce(event = ArchiveEvent.DeleteClicked))
        assertTrue(deleted.resultOf(event = ArchiveEvent.DeleteClicked).sideEffects.isEmpty())
        assertEquals(undone, undone.reduce(event = ArchiveEvent.DeleteUndone))
    }

    @Test
    fun failedRemovalRestoresOnlyThatDeletion() {
        val state = loaded.delete(key = "1")
            .delete(key = "2")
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
        val synced = loaded.delete(key = "1")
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
        val state = loaded.delete(key = "1")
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

    private fun ArchiveUiState.delete(key: String): ArchiveUiState =
        select(key = key).reduce(event = ArchiveEvent.DeleteClicked)

    private fun ArchiveUiState.select(key: String): ArchiveUiState =
        reduce(event = ArchiveEvent.ItemLongClicked(list = ArchiveList.SavedSticker, key = key))

    private fun ArchiveUiState.reduce(event: ArchiveEvent): ArchiveUiState = resultOf(event = event).newState

    private fun ArchiveUiState.resultOf(event: ArchiveEvent): ReducerResult<ArchiveUiState, ArchiveSideEffect> =
        reducer.reduce(currentState = this, event = event)

    private fun deletion(id: Int, key: String): ArchiveDeletion =
        ArchiveDeletion(id = id, list = ArchiveList.SavedSticker, keys = setOf(element = key))

    private fun sticker(id: Long): SavedSticker =
        SavedSticker(id = id, name = "sticker", firstMood = "TRENDING", secondMood = "MEME", imageUrl = "")
}
