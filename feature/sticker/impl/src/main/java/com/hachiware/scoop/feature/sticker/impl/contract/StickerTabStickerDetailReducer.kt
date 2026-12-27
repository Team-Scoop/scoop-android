package com.hachiware.scoop.feature.sticker.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

/** 스티커 상세 화면의 상태 전이를 계산한다. */
internal class StickerTabStickerDetailReducer :
    Reducer<StickerTabStickerDetailUiState, StickerTabStickerDetailEvent, StickerTabStickerDetailSideEffect> {
    override fun reduce(
        currentState: StickerTabStickerDetailUiState,
        event: StickerTabStickerDetailEvent,
    ): ReducerResult<StickerTabStickerDetailUiState, StickerTabStickerDetailSideEffect> = when (event) {
        is StickerTabStickerDetailEvent.SaveStateLoaded -> ReducerResult(
            newState = currentState.copy(isSaved = event.isSaved),
        )

        StickerTabStickerDetailEvent.SaveUpdateStarted -> ReducerResult(
            newState = currentState.copy(isSaveUpdating = true),
        )

        is StickerTabStickerDetailEvent.SaveUpdateSucceeded -> reducerResult(
            newState = currentState.copy(
                isSaved = event.isSaved,
                isSaveUpdating = false,
            ),
            sideEffect = StickerTabStickerDetailSideEffect.ShowSaveSnackbar(
                message = if (event.isSaved) "스티커를 저장했어요" else "저장을 취소했어요",
                isSaved = event.isSaved,
            ),
        )

        StickerTabStickerDetailEvent.SaveUpdateFailed -> ReducerResult(
            newState = currentState.copy(isSaveUpdating = false),
        )
    }
}
