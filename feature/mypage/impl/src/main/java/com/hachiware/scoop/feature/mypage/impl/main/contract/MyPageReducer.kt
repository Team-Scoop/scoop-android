package com.hachiware.scoop.feature.mypage.impl.main.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

internal class MyPageReducer : Reducer<MyPageUiState, MyPageEvent, MyPageSideEffect> {
    override fun reduce(
        currentState: MyPageUiState,
        event: MyPageEvent,
    ): ReducerResult<MyPageUiState, MyPageSideEffect> = when (event) {
        MyPageEvent.BackClicked -> reducerResult(
            newState = currentState,
            sideEffect = MyPageSideEffect.NavigateBack,
        )

        MyPageEvent.TermsClicked -> reducerResult(
            newState = currentState,
            sideEffect = MyPageSideEffect.OpenTerms,
        )

        MyPageEvent.PrivacyPolicyClicked -> reducerResult(
            newState = currentState,
            sideEffect = MyPageSideEffect.OpenPrivacyPolicy,
        )

        MyPageEvent.LicenseClicked -> reducerResult(
            newState = currentState,
            sideEffect = MyPageSideEffect.NavigateToLicense,
        )

        MyPageEvent.WithdrawClicked -> reducerResult(
            newState = currentState,
            sideEffect = MyPageSideEffect.NavigateToWithdraw,
        )

        MyPageEvent.LogoutFailed -> reducerResult(
            newState = currentState.copy(isSubmitting = false),
            sideEffect = MyPageSideEffect.ShowRetryMessage,
        )

        MyPageEvent.LogoutSucceeded -> reducerResult(
            newState = MyPageUiState(),
            sideEffect = MyPageSideEffect.NavigateToLogin,
        )

        MyPageEvent.LogoutClicked -> reducerResult(
            newState = currentState.copy(isLogoutVisible = true),
        )

        MyPageEvent.CancelClicked -> reducerResult(
            newState = currentState.copy(isLogoutVisible = false),
        )

        MyPageEvent.ConfirmClicked -> if (currentState.isLogoutVisible && !currentState.isSubmitting) {
            reducerResult(
                newState = currentState.copy(isSubmitting = true),
                sideEffect = MyPageSideEffect.RequestLogout,
            )
        } else {
            reducerResult(newState = currentState)
        }
    }
}
