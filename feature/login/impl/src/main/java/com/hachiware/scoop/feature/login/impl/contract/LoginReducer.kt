package com.hachiware.scoop.feature.login.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

internal class LoginReducer : Reducer<LoginUiState, LoginEvent, LoginSideEffect> {
    override fun reduce(
        currentState: LoginUiState,
        event: LoginEvent,
    ): ReducerResult<LoginUiState, LoginSideEffect> = when (event) {
        LoginEvent.LoginClicked -> {
            if (currentState.isLoading) {
                reducerResult(newState = currentState)
            } else {
                reducerResult(
                    newState = currentState.copy(isLoading = true),
                    sideEffect = LoginSideEffect.RequestKakaoAccountLogin,
                )
            }
        }

        LoginEvent.KakaoLoginCancelled -> reducerResult(
            newState = currentState.copy(isLoading = false),
        )

        is LoginEvent.KakaoLoginFailed -> reducerResult(
            newState = currentState.copy(isLoading = false),
            sideEffect = LoginSideEffect.ShowError(message = event.message),
        )

        LoginEvent.AuthLoginSucceeded -> reducerResult(
            newState = currentState.copy(isLoading = false),
            sideEffect = LoginSideEffect.NavigateToHome,
        )

        is LoginEvent.AuthLoginFailed -> reducerResult(
            newState = currentState.copy(isLoading = false),
            sideEffect = LoginSideEffect.ShowError(message = event.message),
        )
    }
}
