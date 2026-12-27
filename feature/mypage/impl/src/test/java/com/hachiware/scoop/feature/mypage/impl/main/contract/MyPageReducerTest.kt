package com.hachiware.scoop.feature.mypage.impl.main.contract

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MyPageReducerTest {
    private val reducer = MyPageReducer()
    private val opened = reducer.reduce(
        currentState = MyPageUiState(),
        event = MyPageEvent.LogoutClicked,
    )

    @Test
    fun cancelClosesPopupWithoutRequest() {
        assertTrue(opened.newState.isLogoutVisible)
        assertTrue(opened.sideEffects.isEmpty())

        val cancelled = reducer.reduce(currentState = opened.newState, event = MyPageEvent.CancelClicked)

        assertEquals(MyPageUiState(), cancelled.newState)
        assertTrue(cancelled.sideEffects.isEmpty())
    }

    @Test
    fun confirmRequestsLogoutOnlyOncePerPopup() {
        val confirmed = reducer.reduce(currentState = opened.newState, event = MyPageEvent.ConfirmClicked)
        val repeated = reducer.reduce(currentState = confirmed.newState, event = MyPageEvent.ConfirmClicked)

        assertEquals(opened.newState.copy(isSubmitting = true), confirmed.newState)
        assertEquals(MyPageSideEffect.RequestLogout, confirmed.sideEffects.single())
        assertTrue(repeated.sideEffects.isEmpty())
    }

    @Test
    fun backClickedEmitsNavigateBack() {
        val result = reducer.reduce(currentState = MyPageUiState(), event = MyPageEvent.BackClicked)

        assertEquals(MyPageSideEffect.NavigateBack, result.sideEffects.single())
    }

    @Test
    fun licenseClickedEmitsNavigateToLicense() {
        val result = reducer.reduce(currentState = MyPageUiState(), event = MyPageEvent.LicenseClicked)

        assertEquals(MyPageSideEffect.NavigateToLicense, result.sideEffects.single())
    }

    @Test
    fun withdrawClickedEmitsNavigateToWithdraw() {
        val result = reducer.reduce(currentState = MyPageUiState(), event = MyPageEvent.WithdrawClicked)

        assertEquals(MyPageSideEffect.NavigateToWithdraw, result.sideEffects.single())
    }

    @Test
    fun logoutSucceededEmitsNavigateToLogin() {
        val result = reducer.reduce(currentState = MyPageUiState(), event = MyPageEvent.LogoutSucceeded)

        assertEquals(MyPageSideEffect.NavigateToLogin, result.sideEffects.single())
    }
}
