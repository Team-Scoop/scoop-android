package com.hachiware.scoop.feature.edit.impl.contract

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditReducerPhotoTest {
    private val reducer = EditReducer()
    private val initial = EditUiState()
    private val moved =
        initial.photoTransform.copy(centerX = 0.2f, scale = 2f, rotationDegrees = 30f)

    private fun EditUiState.after(event: EditEvent): EditUiState =
        reducer.reduce(currentState = this, event = event).newState

    @Test
    fun photoMoveCanBeUndoneAndRedone() {
        val committed = initial.after(event = EditEvent.PhotoTransformCommitted(transform = moved))
        val undone = committed.after(event = EditEvent.UndoClicked)

        assertEquals(moved, committed.photoTransform)
        assertTrue(committed.hasEditHistory)
        assertEquals(initial.photoTransform, undone.photoTransform)
        assertEquals(moved, undone.after(event = EditEvent.RedoClicked).photoTransform)
    }

    @Test
    fun unchangedPhotoDoesNotCreateHistory() {
        val state = initial.after(
            event = EditEvent.PhotoTransformCommitted(transform = initial.photoTransform),
        )

        assertFalse(state.hasEditHistory)
    }

    @Test
    fun saveExportsMovedPhoto() {
        val sharing = initial
            .after(event = EditEvent.PhotoTransformCommitted(transform = moved))
            .after(event = EditEvent.NextClicked)
        val effect = reducer.reduce(currentState = sharing, event = EditEvent.SaveClicked)
            .sideEffects.single() as EditSideEffect.SaveImage

        assertEquals(moved, effect.export.photoTransform)
    }
}
