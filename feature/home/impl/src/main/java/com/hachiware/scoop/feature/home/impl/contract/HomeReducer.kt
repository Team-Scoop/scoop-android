package com.hachiware.scoop.feature.home.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

/** 홈 화면의 상태 전이를 계산한다. */
internal class HomeReducer : Reducer<HomeUiState, HomeEvent, HomeSideEffect> {
    override fun reduce(
        currentState: HomeUiState,
        event: HomeEvent,
    ): ReducerResult<HomeUiState, HomeSideEffect> = ReducerResult(newState = currentState)
}
