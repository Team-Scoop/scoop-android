package com.hachiware.scoop.feature.onboarding.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

internal class OnboardingReducer : Reducer<OnboardingUiState, OnboardingEvent, OnboardingSideEffect> {
    override fun reduce(
        currentState: OnboardingUiState,
        event: OnboardingEvent,
    ): ReducerResult<OnboardingUiState, OnboardingSideEffect> = when (event) {
        is OnboardingEvent.PageChanged -> {
            val pageCount = currentState.pages.size
            if (pageCount == 0) {
                reducerResult(newState = currentState)
            } else {
                val normalizedIndex = ((event.pageIndex % pageCount) + pageCount) % pageCount
                reducerResult(newState = currentState.copy(currentPageIndex = normalizedIndex))
            }
        }

        OnboardingEvent.StartClicked -> reducerResult(
            newState = currentState,
            sideEffect = OnboardingSideEffect.NavigateToLogin,
        )
    }
}
