package com.hachiware.scoop.feature.intake.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

/** 이벤트로 다음 상태와 효과를 계산한다. */
internal class IntakeReducer : Reducer<IntakeUiState, IntakeEvent, IntakeSideEffect> {
    override fun reduce(
        currentState: IntakeUiState,
        event: IntakeEvent,
    ): ReducerResult<IntakeUiState, IntakeSideEffect> = when (event) {
        IntakeEvent.BackClicked -> reducerResult(
            newState = currentState,
            sideEffect = IntakeSideEffect.NavigateToBack,
        )
    }
}
