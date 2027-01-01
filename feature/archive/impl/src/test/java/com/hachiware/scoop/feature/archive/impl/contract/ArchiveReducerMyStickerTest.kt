package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.domain.archive.model.ArchiveSortOrder
import com.hachiware.scoop.domain.sticker.model.MySticker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArchiveReducerMyStickerTest {
    private val reducer = ArchiveReducer()
    private val loaded = ArchiveUiState(stickerFilter = ArchiveStickerFilter.Mine)
        .reduce(event = changed(2L, 3L, 1L))

    @Test
    fun sortOrderFollowsSavedTime() {
        assertEquals(listOf("3", "2", "1"), loaded.visibleKeys)
        assertEquals(
            listOf("3", "2", "1"),
            loaded.copy(stickerSortOrder = ArchiveSortOrder.Frequent).visibleKeys,
        )
        assertEquals(
            listOf("1", "2", "3"),
            loaded.copy(stickerSortOrder = ArchiveSortOrder.Oldest).visibleKeys,
        )
    }

    @Test
    fun createdStickerComesFirstEvenWhenSortedByOldest() {
        val state = loaded.copy(stickerSortOrder = ArchiveSortOrder.Oldest)
            .reduce(event = changed(4L, 3L, 2L, 1L))

        assertEquals("4", state.visibleKeys.first())
        assertEquals("4", state.addedStickerKey)
    }

    @Test
    fun firstLoadAndOtherListsKeepSortOrder() {
        val saved = loaded.copy(
            stickerFilter = ArchiveStickerFilter.Saved,
            stickerSortOrder = ArchiveSortOrder.Oldest,
        ).reduce(event = changed(4L, 3L, 2L, 1L))

        assertNull(loaded.addedStickerKey)
        assertEquals(ArchiveSortOrder.Oldest, saved.stickerSortOrder)
        assertNull(saved.addedStickerKey)
    }

    @Test
    fun createClickOpensPhotoPickerOnlyOnce() {
        val first = reducer.reduce(currentState = loaded, event = ArchiveEvent.CreateStickerClicked)
        val second =
            reducer.reduce(currentState = first.newState, event = ArchiveEvent.CreateStickerClicked)

        assertEquals(
            listOf(element = ArchiveSideEffect.LaunchStickerPhotoPicker),
            first.sideEffects
        )
        assertTrue(second.sideEffects.isEmpty())
        assertTrue(first.newState.reduce(event = ArchiveEvent.PhotoPickerClosed).canUseStickers)
    }

    @Test
    fun createButtonIsShownOnlyInMyStickers() {
        val selecting = loaded.reduce(
            event = ArchiveEvent.ItemLongClicked(
                list = ArchiveList.MySticker,
                key = "1"
            )
        )

        assertTrue(loaded.isCreateButtonVisible)
        assertFalse(loaded.copy(stickerFilter = ArchiveStickerFilter.Saved).isCreateButtonVisible)
        assertFalse(loaded.copy(selectedTab = ArchiveTab.Template).isCreateButtonVisible)
        assertFalse(selecting.isCreateButtonVisible)
    }

    @Test
    fun deletionNeedsConfirmationAndCannotBeUndone() {
        val confirming = loaded.confirming("1")
        val result = reducer.reduce(currentState = confirming, event = ArchiveEvent.DeleteConfirmed)
        val deleted = result.newState
        val repeated = reducer.reduce(currentState = deleted, event = ArchiveEvent.DeleteConfirmed)

        assertTrue(confirming.isDeleteConfirmVisible)
        assertEquals(loaded.visibleKeys, confirming.visibleKeys)
        assertEquals(
            listOf(element = ArchiveSideEffect.DeleteMyStickers(keys = setOf(element = "1"))),
            result.sideEffects,
        )
        assertTrue(repeated.sideEffects.isEmpty())
        assertNull(deleted.pendingDeletion)
        assertFalse(deleted.isSelectionMode)
        assertEquals(listOf("3", "2"), deleted.reduce(event = ArchiveEvent.DeleteUndone).visibleKeys)
    }

    @Test
    fun partialDeletionOnlyRestoresFailedStickers() {
        val state = loaded.confirming("1", "2")
            .reduce(event = ArchiveEvent.DeleteConfirmed)
            .reduce(event = ArchiveEvent.DeletionFailed(list = ArchiveList.MySticker, keys = setOf(element = "2")))

        assertEquals(listOf("3", "2"), state.visibleKeys)
    }

    @Test
    fun failedDeletionShowsStickerAgain() {
        val state = loaded.confirming("1")
            .reduce(event = ArchiveEvent.DeleteConfirmed)
            .reduce(event = ArchiveEvent.DeletionFailed(list = ArchiveList.MySticker, keys = setOf(element = "1")))

        assertEquals(loaded.visibleKeys, state.visibleKeys)
    }

    private fun ArchiveUiState.confirming(vararg keys: String): ArchiveUiState =
        keys.fold(initial = this) { state, key ->
            state.reduce(event = ArchiveEvent.ItemLongClicked(list = ArchiveList.MySticker, key = key))
        }.reduce(event = ArchiveEvent.DeleteClicked)

    private fun changed(vararg ids: Long): ArchiveEvent = ArchiveEvent.MyStickersChanged(
        stickers = ids.map { id ->
            MySticker(id = "$id", imagePath = "", width = 1, height = 1, savedAtMillis = id)
        },
    )

    private fun ArchiveUiState.reduce(event: ArchiveEvent): ArchiveUiState =
        reducer.reduce(currentState = this, event = event).newState
}
