package com.hachiware.scoop.feature.sticker.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult
import com.hachiware.scoop.domain.sticker.model.StickerSubCategory

/** 스티커 카테고리 상세 화면의 상태 전이를 계산한다. */
internal class StickerCategoryDetailReducer :
    Reducer<StickerCategoryDetailUiState, StickerCategoryDetailEvent, StickerCategoryDetailSideEffect> {
    override fun reduce(
        currentState: StickerCategoryDetailUiState,
        event: StickerCategoryDetailEvent,
    ): ReducerResult<StickerCategoryDetailUiState, StickerCategoryDetailSideEffect> = when (event) {
        is StickerCategoryDetailEvent.StickersLoaded -> {
            val categoryStickers = event.stickers
                .filter { sticker -> sticker.firstStickerMood == currentState.category }
                .map { sticker -> sticker.toPreviewUiItem() }
            val visibleStickers = filterStickers(
                allStickers = categoryStickers,
                subCategory = currentState.selectedSubCategory,
            )
            reducerResult(
                newState = currentState.copy(
                    allCategoryStickers = categoryStickers,
                    stickers = visibleStickers,
                    isLoaded = true,
                ),
            )
        }

        StickerCategoryDetailEvent.StickersLoadFailed -> reducerResult(
            newState = currentState.copy(isLoaded = true),
        )

        is StickerCategoryDetailEvent.SubCategorySelected -> reducerResult(
            newState = currentState.copy(
                selectedSubCategory = event.subCategory,
                stickers = filterStickers(
                    allStickers = currentState.allCategoryStickers,
                    subCategory = event.subCategory,
                ),
            ),
        )
    }

    private fun filterStickers(
        allStickers: List<StickerPreviewUiItem>,
        subCategory: StickerSubCategory?,
    ): List<StickerPreviewUiItem> {
        if (subCategory == null || subCategory == StickerSubCategory.ALL) {
            return allStickers
        }
        return allStickers.filter { sticker -> sticker.secondStickerMood == subCategory }
    }
}
