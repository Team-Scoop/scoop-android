package com.hachiware.scoop.feature.sticker.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

/** 스티커 카테고리 상세 화면의 상태 전이를 계산한다. */
internal class StickerCategoryDetailReducer :
    Reducer<StickerCategoryDetailUiState, StickerCategoryDetailEvent, StickerCategoryDetailSideEffect> {
    override fun reduce(
        currentState: StickerCategoryDetailUiState,
        event: StickerCategoryDetailEvent,
    ): ReducerResult<StickerCategoryDetailUiState, StickerCategoryDetailSideEffect> = when (event) {
        is StickerCategoryDetailEvent.SubCategorySelected -> reducerResult(
            newState = currentState.copy(
                selectedSubCategory = event.subCategory,
                stickers = event.stickers,
            ),
        )
    }
}
