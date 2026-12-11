package com.hachiware.scoop.feature.home.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

/** 홈 화면의 상태 전이를 계산한다. */
internal class HomeReducer : Reducer<HomeUiState, HomeEvent, HomeSideEffect> {
    override fun reduce(
        currentState: HomeUiState,
        event: HomeEvent,
    ): ReducerResult<HomeUiState, HomeSideEffect> = when (event) {
        is HomeEvent.TodayScoopCategoriesLoaded -> ReducerResult(
            newState = currentState.copy(todayScoopCategories = event.categories),
        )
        is HomeEvent.MoodDiscoveryCategoriesLoaded -> ReducerResult(
            newState = currentState.copy(moodDiscoveryCategories = event.categories),
        )
        is HomeEvent.StickerRecommendImagesLoaded -> ReducerResult(
            newState = currentState.copy(stickerRecommendImages = event.images),
        )
    }
}
