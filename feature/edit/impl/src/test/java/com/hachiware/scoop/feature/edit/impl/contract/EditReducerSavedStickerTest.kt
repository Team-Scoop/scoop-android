package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.sticker.model.SavedSticker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditReducerSavedStickerTest {
    private val reducer = EditReducer()

    private fun EditUiState.after(event: EditEvent): EditUiState =
        reducer.reduce(currentState = this, event = event).newState

    @Test
    fun savedStickersAreVisibleOnlyOnSavedTabInStickerMode() {
        val saved = EditUiState()
            .after(event = EditEvent.StickerToolClicked)
            .after(event = EditEvent.StickerTabClicked(tab = StickerTab.Saved))
        val otherTab = saved.after(
            event = EditEvent.StickerTabClicked(tab = StickerTab.MyStickers),
        )

        assertTrue(saved.isSavedStickersVisible)
        assertFalse(otherTab.isSavedStickersVisible)
        assertFalse(saved.after(event = EditEvent.BackClicked).isSavedStickersVisible)
    }

    @Test
    fun loadedStickersKeepServerOrder() {
        val stickers = listOf(2L, 1L).map { id ->
            SavedSticker(id = id, name = "", firstMood = "", secondMood = "", imageUrl = "https://example.com/$id.png")
        }
        val result = reducer.reduce(
            currentState = EditUiState(),
            event = EditEvent.SavedStickersLoaded(stickers = stickers),
        )

        assertEquals(stickers, result.newState.savedStickers)
    }

    @Test
    fun remoteStickerIsPlacedOnlyAfterImageIsReady() {
        val key = "url:https://example.com/1.png"
        val request = RemoteStickerRequest(stickerKey = key, stickerId = 1L)
        val clicked = reducer.reduce(
            currentState = EditUiState(),
            event = EditEvent.RemoteStickerClicked(request = request),
        )
        val placed = clicked.newState.after(event = EditEvent.RemoteStickerReady(request = request))
        val failed = clicked.newState.after(event = EditEvent.RemoteStickerFailed(request = request))

        assertEquals(listOf(element = EditSideEffect.LoadRemoteSticker(request = request)), clicked.sideEffects)
        assertFalse(clicked.newState.hasEditHistory)
        assertEquals(listOf(element = key), placed.stickers.map { sticker -> sticker.stickerKey })
        assertEquals(placed.stickers.single().id, placed.selectedStickerId)
        assertFalse(failed.hasEditHistory)
        assertTrue(failed.pendingStickers.isEmpty())
    }

    @Test
    fun repeatedClicksPlaceStickerAsManyTimes() {
        val key = "url:https://example.com/1.png"
        val request = RemoteStickerRequest(stickerKey = key, stickerId = 1L)
        val click = EditEvent.RemoteStickerClicked(request = request)
        val ready = EditEvent.RemoteStickerReady(request = request)
        val placed = EditUiState().after(event = click).after(event = click)
            .after(event = ready).after(event = ready)

        assertEquals(2, placed.stickers.size)
    }

    @Test
    fun undoAndNextCancelPendingRemoteSticker() {
        val key = "url:https://example.com/1.png"
        val request = RemoteStickerRequest(stickerKey = key, stickerId = 1L)
        val pending = EditUiState().after(event = EditEvent.StickerAdded(stickerKey = "mine"))
            .after(event = EditEvent.RemoteStickerClicked(request = request))

        listOf(EditEvent.UndoClicked, EditEvent.NextClicked).forEach { event ->
            val canceled = reducer.reduce(currentState = pending, event = event)
            val late = canceled.newState.after(event = EditEvent.RemoteStickerReady(request = request))

            assertEquals(listOf(element = EditSideEffect.CancelRemoteStickers), canceled.sideEffects)
            assertEquals(canceled.newState, late)
        }
    }
}
