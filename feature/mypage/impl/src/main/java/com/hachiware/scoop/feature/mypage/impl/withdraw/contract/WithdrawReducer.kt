package com.hachiware.scoop.feature.mypage.impl.withdraw.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

internal class WithdrawReducer : Reducer<WithdrawUiState, WithdrawEvent, WithdrawSideEffect> {
    override fun reduce(
        currentState: WithdrawUiState,
        event: WithdrawEvent,
    ): ReducerResult<WithdrawUiState, WithdrawSideEffect> = when (event) {
        WithdrawEvent.BackClicked -> reducerResult(
            newState = currentState,
            sideEffect = WithdrawSideEffect.NavigateBack,
        )

        WithdrawEvent.WithdrawFailed -> reducerResult(
            newState = currentState.copy(isSubmitting = false),
            sideEffect = WithdrawSideEffect.ShowRetryMessage,
        )

        WithdrawEvent.WithdrawSucceeded -> reducerResult(
            newState = WithdrawUiState(),
            sideEffect = WithdrawSideEffect.NavigateToWithdrawComplete,
        )

        WithdrawEvent.WithdrawClicked -> reducerResult(
            newState = currentState.copy(isConfirmVisible = true),
        )

        WithdrawEvent.CancelClicked -> reducerResult(
            newState = currentState.copy(isConfirmVisible = false),
        )

        WithdrawEvent.ConfirmClicked -> if (currentState.isConfirmVisible && !currentState.isSubmitting) {
            reducerResult(
                newState = currentState.copy(isSubmitting = true),
                sideEffect = WithdrawSideEffect.RequestWithdraw,
            )
        } else {
            reducerResult(newState = currentState)
        }
    }
}
