package com.hachiware.scoop.feature.sticker.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

/** 스티커 템플릿 상세 목록 화면의 상태 전이를 계산한다. */
internal class StickerTabListReducer :
    Reducer<StickerTabListUiState, StickerTabListEvent, StickerTabListSideEffect> {
    override fun reduce(
        currentState: StickerTabListUiState,
        event: StickerTabListEvent,
    ): ReducerResult<StickerTabListUiState, StickerTabListSideEffect> = when (event) {
        is StickerTabListEvent.TemplatesLoaded -> ReducerResult(
            newState = currentState.copy(categories = event.templates),
        )

        is StickerTabListEvent.TemplateSelected -> ReducerResult(
            newState = currentState.copy(selectedKeyword = event.keyword),
        )
    }
}
