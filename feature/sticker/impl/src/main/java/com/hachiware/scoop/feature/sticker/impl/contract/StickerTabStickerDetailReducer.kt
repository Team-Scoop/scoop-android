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
        is StickerTabStickerDetailEvent.ToggleSave -> ReducerResult(
            newState = currentState.copy(isSaved = !currentState.isSaved),
        )
    }
}
