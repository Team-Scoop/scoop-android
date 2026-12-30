package com.hachiware.scoop.feature.sticker.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult
import com.hachiware.scoop.domain.sticker.model.StickerCategory

/** 스티커 화면의 상태 전이를 계산한다. */
internal class StickerReducer : Reducer<StickerUiState, StickerEvent, StickerSideEffect> {
    override fun reduce(
        currentState: StickerUiState,
        event: StickerEvent,
    ): ReducerResult<StickerUiState, StickerSideEffect> = when (event) {
        is StickerEvent.StickersLoaded -> {
            val groupedByCategory = event.stickers
                .filter { sticker -> sticker.firstStickerMood != null }
                .groupBy { sticker -> requireNotNull(value = sticker.firstStickerMood) }

            val sections = StickerCategory.entries.mapNotNull { category ->
                val matchedStickers = groupedByCategory[category]
                    ?.map { sticker -> sticker.toPreviewUiItem() }
                    .orEmpty()
                if (matchedStickers.isEmpty()) {
                    null
                } else {
                    StickerCategorySectionUiModel(
                        category = category,
                        stickers = matchedStickers,
                    )
                }
            }
            ReducerResult(
                newState = currentState.copy(categorySections = sections),
            )
        }

        StickerEvent.RefreshStarted -> ReducerResult(
            newState = currentState.copy(isRefreshing = true),
        )

        StickerEvent.RefreshFinished -> ReducerResult(
            newState = currentState.copy(isRefreshing = false),
        )

        is StickerEvent.CategoriesLoaded -> {
            val maxIndex = (event.categories.size - 1).coerceAtLeast(minimumValue = 0)
            ReducerResult(
                newState = currentState.copy(
                    categories = event.categories,
                    selectedCategoryIndex = currentState.selectedCategoryIndex.coerceIn(
                        minimumValue = 0,
                        maximumValue = maxIndex,
                    ),
                ),
            )
        }

        is StickerEvent.CategoryFocused -> ReducerResult(
            newState = currentState.copy(selectedCategoryIndex = event.index),
        )
    }
}
