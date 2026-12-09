package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

/** 조회 요청은 효과로 전달하고, 조회 결과와 입력은 화면 상태에 반영한다. */
internal class EditReducer : Reducer<EditUiState, EditEvent, EditSideEffect> {
    override fun reduce(
        currentState: EditUiState,
        event: EditEvent,
    ): ReducerResult<EditUiState, EditSideEffect> = when (event) {
        is EditEvent.RequestEdit -> ReducerResult(
            newState = currentState,
            sideEffects = listOf(element = EditSideEffect.LoadEdit),
        )

        is EditEvent.EditLoaded -> ReducerResult(
            newState = currentState.copy(title = event.title),
        )

        is EditEvent.TitleChanged -> ReducerResult(
            newState = currentState.copy(title = event.title),
        )
    }
}
