package com.hachiware.scoop.feature.onboarding.impl

import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.feature.onboarding.impl.contract.OnboardingEvent
import com.hachiware.scoop.feature.onboarding.impl.contract.OnboardingReducer
import com.hachiware.scoop.feature.onboarding.impl.contract.OnboardingSideEffect
import com.hachiware.scoop.feature.onboarding.impl.contract.OnboardingUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class OnboardingViewModel @Inject constructor() :
    BaseViewModel<OnboardingUiState, OnboardingEvent, OnboardingSideEffect>(
        initialState = OnboardingUiState(),
        reducer = OnboardingReducer(),
    ) {
    fun onPageChanged(pageIndex: Int) {
        sendEvent(event = OnboardingEvent.PageChanged(pageIndex = pageIndex))
    }

    fun onStartClick() {
        sendEvent(event = OnboardingEvent.StartClicked)
    }
}
