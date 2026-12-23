package com.hachiware.scoop.feature.edit.impl.contract

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditReducerOverflowTest {
    private val reducer = EditReducer()

    private fun EditUiState.after(event: EditEvent): EditUiState =
        reducer.reduce(currentState = this, event = event).newState

    @Test
    fun overflowShowsWarningUntilDismissed() {
        val warned = EditUiState().after(event = EditEvent.StickerOverflowed)

        assertTrue(warned.isOverflowWarningVisible)
        assertFalse(warned.after(event = EditEvent.OverflowWarningDismissed).isOverflowWarningVisible)
    }

    @Test
    fun deleteUndoOrSharingHidesWarning() {
        val warned = EditUiState(isOverflowWarningVisible = true)

        listOf(
            elements = arrayOf(
                EditEvent.StickerDeleted(id = 0L),
                EditEvent.UndoClicked,
                EditEvent.RedoClicked,
                EditEvent.NextClicked,
            ),
        ).forEach { event ->
            assertFalse("$event", warned.after(event = event).isOverflowWarningVisible)
        }
    }

    @Test
    fun grabbingStickerAgainKeepsWarning() {
        val warned = EditUiState(isOverflowWarningVisible = true)

        assertTrue(warned.after(event = EditEvent.StickerGestureStarted(id = 0L)).isOverflowWarningVisible)
    }

    @Test
    fun warningIsShownOnlyOnce() {
        val dismissed = EditUiState()
            .after(event = EditEvent.StickerOverflowed)
            .after(event = EditEvent.OverflowWarningDismissed)

        assertFalse(dismissed.after(event = EditEvent.StickerOverflowed).isOverflowWarningVisible)
    }

    @Test
    fun warningIsNotShownOutsideEditingMode() {
        val state = EditUiState(mode = EditMode.Sharing).after(event = EditEvent.StickerOverflowed)

        assertFalse(state.isOverflowWarningVisible)
        assertFalse(state.hasShownOverflowWarning)
    }
}
