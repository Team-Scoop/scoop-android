package com.hachiware.scoop.feature.home.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

/** 홈 화면의 상태 전이를 계산한다. */
internal class HomeReducer : Reducer<HomeUiState, HomeEvent, HomeSideEffect> {
    override fun reduce(
        currentState: HomeUiState,
        event: HomeEvent,
    ): ReducerResult<HomeUiState, HomeSideEffect> = when (event) {
        HomeEvent.MoveToNextSection -> {
            val nextIndex = (currentState.currentSectionIndex + 1)
                .coerceAtMost(maximumValue = currentState.templateSections.lastIndex)
            ReducerResult(
                newState = currentState.copy(currentSectionIndex = nextIndex),
            )
        }
        HomeEvent.MoveToPreviousSection -> {
            val previousIndex = (currentState.currentSectionIndex - 1)
                .coerceAtLeast(minimumValue = 0)
            ReducerResult(
                newState = currentState.copy(currentSectionIndex = previousIndex),
            )
        }
        HomeEvent.OpenTemplateSelector -> ReducerResult(
            newState = currentState.copy(
                isTemplateSelectorVisible = true,
                pendingSelectedSectionIndex = null,
            ),
        )
        HomeEvent.DismissTemplateSelector -> ReducerResult(
            newState = currentState.copy(
                isTemplateSelectorVisible = false,
                pendingSelectedSectionIndex = null,
            ),
        )
        is HomeEvent.ToggleTemplateSelectorSection -> {
            val nextSelectedIndex = if (currentState.pendingSelectedSectionIndex == event.sectionIndex) {
                null
            } else {
                event.sectionIndex
            }
            ReducerResult(
                newState = currentState.copy(pendingSelectedSectionIndex = nextSelectedIndex),
            )
        }
        HomeEvent.ConfirmTemplateSelection -> {
            val targetIndex = (currentState.pendingSelectedSectionIndex ?: currentState.currentSectionIndex)
                .coerceIn(minimumValue = 0, maximumValue = currentState.templateSections.lastIndex)
            ReducerResult(
                newState = currentState.copy(
                    currentSectionIndex = targetIndex,
                    isTemplateSelectorVisible = false,
                    pendingSelectedSectionIndex = null,
                ),
            )
        }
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
