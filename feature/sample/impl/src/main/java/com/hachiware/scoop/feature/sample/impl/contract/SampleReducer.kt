package com.hachiware.scoop.feature.sample.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

/** 목적지 ID 클릭은 토스트 효과로 전달하고, 샘플 조회 결과는 화면 상태에 반영한다. */
internal class SampleReducer : Reducer<SampleUiState, SampleEvent, SampleSideEffect> {
    override fun reduce(
        currentState: SampleUiState,
        event: SampleEvent,
    ): ReducerResult<SampleUiState, SampleSideEffect> = when (event) {
        SampleEvent.BackClicked -> reducerResult(
            newState = currentState,
            sideEffect = SampleSideEffect.NavigateToBack,
        )

        SampleEvent.DestinationIdClicked -> reducerResult(
            newState = currentState,
            sideEffect = SampleSideEffect.ShowToast(message = currentState.destinationId),
        )

        is SampleEvent.RequestSample -> reducerResult(
            newState = currentState,
            sideEffect = SampleSideEffect.LoadSample,
        )

        is SampleEvent.SampleLoaded -> reducerResult(
            newState = currentState.copy(sampleId = event.id),
        )
    }
}
