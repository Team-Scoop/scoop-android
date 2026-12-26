package com.hachiware.scoop.feature.intake.impl.contract

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IntakeReducerTest {
    private val reducer = IntakeReducer()

    @Test
    fun backDuringSaveOnlyFinishesOnceOnSuccess() {
        val saving = IntakeUiState(isSaving = true)
        val back = reducer.reduce(currentState = saving, event = IntakeEvent.BackClicked)
        assertEquals(saving, back.newState)
        assertTrue(back.sideEffects.isEmpty())

        val saved = reducer.reduce(currentState = back.newState, event = IntakeEvent.StickerSaved)
        assertEquals(listOf(element = IntakeSideEffect.FinishWithSavedSticker), saved.sideEffects)
        assertIgnoresLateEvents(state = saved.newState)
    }

    @Test
    fun backDuringImageLoadOnlyNavigatesOnce() {
        val back = reducer.reduce(
            currentState = IntakeUiState(isLoadingImage = true),
            event = IntakeEvent.BackClicked,
        )
        assertEquals(listOf(element = IntakeSideEffect.NavigateToBack), back.sideEffects)
        assertIgnoresLateEvents(state = back.newState)
    }

    @Test
    fun backIsAllowedAfterSaveFailure() {
        val failed = reducer.reduce(
            currentState = IntakeUiState(isSaving = true),
            event = IntakeEvent.SaveFailed,
        )
        assertTrue(failed.sideEffects.isEmpty())
        val back = reducer.reduce(currentState = failed.newState, event = IntakeEvent.BackClicked)
        assertEquals(listOf(element = IntakeSideEffect.NavigateToBack), back.sideEffects)
    }

    private fun assertIgnoresLateEvents(state: IntakeUiState) {
        val lateEvents = listOf(
            elements = arrayOf(
                IntakeEvent.BackClicked,
                IntakeEvent.StickerSaved,
                IntakeEvent.SaveFailed
            ),
        )
        for (event in lateEvents) {
            val result = reducer.reduce(currentState = state, event = event)
            assertEquals(state, result.newState)
            assertTrue(result.sideEffects.isEmpty())
        }
    }
}
