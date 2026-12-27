package com.hachiware.scoop.feature.mypage.impl.withdraw.contract

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WithdrawReducerTest {
    private val reducer = WithdrawReducer()
    private val opened = reducer.reduce(
        currentState = WithdrawUiState(),
        event = WithdrawEvent.WithdrawClicked,
    )

    @Test
    fun cancelClosesPopupWithoutRequest() {
        assertTrue(opened.newState.isConfirmVisible)
        assertTrue(opened.sideEffects.isEmpty())

        val cancelled = reducer.reduce(currentState = opened.newState, event = WithdrawEvent.CancelClicked)

        assertEquals(WithdrawUiState(), cancelled.newState)
        assertTrue(cancelled.sideEffects.isEmpty())
    }

    @Test
    fun confirmRequestsWithdrawOnlyOncePerPopup() {
        val confirmed = reducer.reduce(currentState = opened.newState, event = WithdrawEvent.ConfirmClicked)
        val repeated = reducer.reduce(currentState = confirmed.newState, event = WithdrawEvent.ConfirmClicked)

        assertEquals(opened.newState.copy(isSubmitting = true), confirmed.newState)
        assertEquals(WithdrawSideEffect.RequestWithdraw, confirmed.sideEffects.single())
        assertTrue(repeated.sideEffects.isEmpty())
    }

    @Test
    fun backClickedEmitsNavigateBack() {
        val result = reducer.reduce(currentState = WithdrawUiState(), event = WithdrawEvent.BackClicked)

        assertEquals(WithdrawSideEffect.NavigateBack, result.sideEffects.single())
    }

    @Test
    fun withdrawSucceededEmitsNavigateToWithdrawComplete() {
        val result = reducer.reduce(currentState = WithdrawUiState(), event = WithdrawEvent.WithdrawSucceeded)

        assertEquals(WithdrawSideEffect.NavigateToWithdrawComplete, result.sideEffects.single())
    }
}
