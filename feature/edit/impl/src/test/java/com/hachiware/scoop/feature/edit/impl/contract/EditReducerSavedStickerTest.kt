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
            .after(event = EditEvent.StickerCategoryClicked(category = StickerCategory.Saved))
        val otherTab = saved.after(
            event = EditEvent.StickerCategoryClicked(category = StickerCategory.MyStickers),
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
}
