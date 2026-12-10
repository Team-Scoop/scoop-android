package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

/**
 * 조회 요청과 화면 이탈은 효과로 전달하고, 조회 결과와 입력은 화면 상태에 반영한다.
 * 뒤로 가기는 저장·공유와 스티커 단계에서는 편집 단계로 돌아가고, 편집 단계에서는 화면을 벗어난다.
 */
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

        is EditEvent.NextClicked -> ReducerResult(
            newState = currentState.copy(mode = EditMode.Sharing),
        )

        is EditEvent.StickerToolClicked -> ReducerResult(
            newState = currentState.copy(mode = EditMode.Sticker),
        )

        is EditEvent.StickerCategoryClicked -> ReducerResult(
            newState = currentState.copy(stickerCategory = event.category),
        )

        is EditEvent.BackClicked -> when (currentState.mode) {
            EditMode.Sharing, EditMode.Sticker -> ReducerResult(
                newState = currentState.copy(mode = EditMode.Editing),
            )

            EditMode.Editing -> ReducerResult(
                newState = currentState,
                sideEffects = listOf(element = EditSideEffect.NavigateBack),
            )
        }
    }
}
