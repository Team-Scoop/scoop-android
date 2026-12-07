package com.hachiware.scoop.feature.sample.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

/** 조회 요청은 효과로 전달하고, 조회 결과는 화면 상태에 반영한다. */
internal class SampleReducer : Reducer<SampleUiState, SampleEvent, SampleSideEffect> {
    override fun reduce(
        currentState: SampleUiState,
        event: SampleEvent,
    ): ReducerResult<SampleUiState, SampleSideEffect> = when (event) {
        is SampleEvent.RequestSample -> ReducerResult(
            newState = currentState,
            sideEffects = listOf(element = SampleSideEffect.LoadSample),
        )

        is SampleEvent.SampleLoaded -> ReducerResult(
            newState = currentState.copy(sampleId = event.id),
        )
    }
}
