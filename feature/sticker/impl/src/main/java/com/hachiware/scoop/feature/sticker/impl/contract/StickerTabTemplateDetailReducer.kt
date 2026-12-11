package com.hachiware.scoop.feature.sticker.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

/** 템플릿 상세 화면의 상태 전이를 계산한다. */
internal class StickerTabTemplateDetailReducer :
    Reducer<StickerTabTemplateDetailUiState, StickerTabTemplateDetailEvent, StickerTabTemplateDetailSideEffect> {
    override fun reduce(
        currentState: StickerTabTemplateDetailUiState,
        event: StickerTabTemplateDetailEvent,
    ): ReducerResult<StickerTabTemplateDetailUiState, StickerTabTemplateDetailSideEffect> = when (event) {
        is StickerTabTemplateDetailEvent.StickersLoaded -> ReducerResult(
            newState = currentState.copy(stickers = event.stickers),
        )
    }
}
