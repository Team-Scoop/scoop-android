package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.sticker.model.MySticker
import com.hachiware.scoop.domain.sticker.model.SavedSticker
import com.hachiware.scoop.domain.sticker.model.StickerCategory
import com.hachiware.scoop.domain.sticker.model.StickerItem
import com.hachiware.scoop.domain.sticker.model.Usage
import org.junit.Assert.assertEquals
import org.junit.Test

class EditReducerUsageTest {
    private val reducer = EditReducer()
    private val url = "https://example.com/7.png"
    private val state = EditUiState(
        savedStickers = listOf(
            element = SavedSticker(id = 7L, name = "", firstMood = "", secondMood = "", imageUrl = url),
        ),
        myStickers = listOf(
            element = MySticker(id = "mine", imagePath = "/mine.png", width = 1, height = 1, savedAtMillis = 0L),
        ),
    )

    private fun EditUiState.effectsOf(event: EditEvent): List<EditSideEffect> =
        reducer.reduce(currentState = this, event = event).sideEffects

    private fun EditUiState.after(event: EditEvent): EditUiState =
        reducer.reduce(currentState = this, event = event).newState

    @Test
    fun catalogStickerIsCountedOnlyWhenPlaced() {
        val key = "url:$url"
        val ready = EditEvent.RemoteStickerReady(stickerKey = key)
        val clicked = state.after(event = EditEvent.RemoteStickerClicked(stickerKey = key))

        assertEquals(
            listOf(element = EditSideEffect.RecordStickerUsage(usage = Usage.CatalogSticker(stickerId = 7L))),
            clicked.effectsOf(event = ready),
        )
        assertEquals(emptyList<EditSideEffect>(), state.effectsOf(event = ready))
    }

    @Test
    fun stickerFromCategoryTabIsCountedWithoutBeingSaved() {
        val key = "url:https://example.com/8.png"
        val loaded = state.after(
            event = EditEvent.CatalogStickersLoaded(
                stickers = listOf(
                    element = StickerItem(
                        id = 8L,
                        name = "",
                        firstStickerMood = StickerCategory.POINT,
                        rawFirstStickerMood = "POINT",
                        secondStickerMood = null,
                        rawSecondStickerMood = "",
                        stickerUrl = "https://example.com/8.png",
                    ),
                ),
            ),
        ).after(event = EditEvent.RemoteStickerClicked(stickerKey = key))

        assertEquals(
            listOf(element = EditSideEffect.RecordStickerUsage(usage = Usage.CatalogSticker(stickerId = 8L))),
            loaded.effectsOf(event = EditEvent.RemoteStickerReady(stickerKey = key)),
        )
    }

    @Test
    fun myStickerIsCountedButBundledStickerIsNot() {
        assertEquals(
            listOf(element = EditSideEffect.RecordStickerUsage(usage = Usage.MySticker(stickerId = "mine"))),
            state.effectsOf(event = EditEvent.StickerAdded(stickerKey = "file:/mine.png")),
        )
        assertEquals(
            emptyList<EditSideEffect>(),
            state.effectsOf(event = EditEvent.StickerAdded(stickerKey = "res:1")),
        )
    }

    @Test
    fun templateIsCountedOnlyWhenApplied() {
        val ready = EditEvent.TemplateStickersReady(templateId = 3L, stickers = emptyList())
        val applying = state.after(event = EditEvent.TemplateToolClicked)
            .after(event = EditEvent.TemplateClicked(templateId = 3L))

        assertEquals(
            listOf(element = EditSideEffect.RecordTemplateUsage(templateId = 3L)),
            applying.effectsOf(event = ready),
        )
        assertEquals(emptyList<EditSideEffect>(), state.effectsOf(event = ready))
    }
}
