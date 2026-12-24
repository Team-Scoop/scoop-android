package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.edit.model.EditDocument
import com.hachiware.scoop.domain.edit.model.EditHistory
import org.junit.Assert.assertEquals
import org.junit.Test

class EditReducerStickerOrderTest {
    private val reducer = EditReducer()
    private val initial = EditUiState(
        history = EditHistory(
            present = EditDocument()
                .addSticker(stickerKey = "a")
                .addSticker(stickerKey = "b")
                .addSticker(stickerKey = "c"),
        ),
    )
    private val moved = initial.stickers.first().transform.copy(centerX = 0.1f)

    private fun EditUiState.after(event: EditEvent): EditUiState =
        reducer.reduce(currentState = this, event = event).newState

    private fun EditUiState.commit(bringToFront: Boolean): EditUiState = after(
        event = EditEvent.StickerTransformCommitted(
            id = 0L,
            transform = moved,
            bringToFront = bringToFront,
        ),
    )

    private val EditUiState.order: List<Long> get() = stickers.map { sticker -> sticker.id }

    @Test
    fun moveWithoutShakeKeepsOrder() {
        assertEquals(
            listOf(elements = arrayOf(0L, 1L, 2L)),
            initial.commit(bringToFront = false).order
        )
    }

    @Test
    fun shakeMoveChangesPositionAndOrderInSingleUndoStep() {
        val raised = initial.commit(bringToFront = true)

        assertEquals(listOf(elements = arrayOf(1L, 2L, 0L)), raised.order)
        assertEquals(moved, raised.stickers.last().transform)
        assertEquals(initial.stickers, raised.after(event = EditEvent.UndoClicked).stickers)
    }
}
