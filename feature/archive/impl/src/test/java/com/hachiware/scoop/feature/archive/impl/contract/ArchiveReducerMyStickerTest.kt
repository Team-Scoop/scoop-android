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
        val confirming = loaded
            .reduce(event = ArchiveEvent.ItemLongClicked(list = ArchiveList.MySticker, key = "1"))
            .reduce(event = ArchiveEvent.DeleteClicked(deletionId = 1))
        val deleted = confirming.reduce(event = ArchiveEvent.DeleteConfirmed(keys = confirming.selectedKeys))

        assertTrue(confirming.isDeleteConfirmVisible)
        assertEquals(loaded.visibleKeys, confirming.visibleKeys)
        assertNull(deleted.pendingDeletion)
        assertFalse(deleted.isSelectionMode)
        assertEquals(listOf("3", "2"), deleted.reduce(event = ArchiveEvent.DeleteUndone).visibleKeys)
    }

    @Test
    fun partialDeletionOnlyRestoresFailedStickers() {
        val state = loaded
            .reduce(event = ArchiveEvent.DeleteConfirmed(keys = setOf("1", "2")))
            .reduce(event = ArchiveEvent.DeletionFailed(list = ArchiveList.MySticker, keys = setOf(element = "2")))

        assertEquals(listOf("3", "2"), state.visibleKeys)
    }

    @Test
    fun failedDeletionShowsStickerAgain() {
        val state = loaded
            .reduce(event = ArchiveEvent.DeleteConfirmed(keys = setOf(element = "1")))
            .reduce(event = ArchiveEvent.DeletionFailed(list = ArchiveList.MySticker, keys = setOf(element = "1")))

        assertEquals(loaded.visibleKeys, state.visibleKeys)
    }

    private fun changed(vararg ids: Long): ArchiveEvent = ArchiveEvent.MyStickersChanged(
        stickers = ids.map { id ->
            MySticker(id = "$id", imagePath = "", width = 1, height = 1, savedAtMillis = id)
        },
    )

    private fun ArchiveUiState.reduce(event: ArchiveEvent): ArchiveUiState =
        reducer.reduce(currentState = this, event = event).newState
}
