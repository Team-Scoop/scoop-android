package com.hachiware.scoop.feature.onboarding.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.onboarding.api.OnboardingKey
import com.hachiware.scoop.feature.onboarding.impl.contract.OnboardingSideEffect
import kotlinx.coroutines.flow.Flow

/** 본 앱이 온보딩 목적지를 등록한다. */
fun EntryProviderScope<NavKey>.registerOnboardingScreen(
    onStartClick: () -> Unit,
) {
    entry<OnboardingKey> {
        val viewModel = hiltViewModel<OnboardingViewModel>()
        OnboardingRoute(
            viewModel = viewModel,
            onStartClick = onStartClick,
        )
    }
}

/** 온보딩 화면의 ViewModel 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun OnboardingRoute(
    viewModel: OnboardingViewModel,
    onStartClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackSideEffect(
        sideEffect = viewModel.sideEffect,
        onNavigateToLogin = onStartClick,
    )
    OnboardingScreen(
        uiState = uiState,
        onPageChanged = viewModel::onPageChanged,
        onStartClick = viewModel::onStartClick,
    )
}

@Composable
private fun TrackSideEffect(
    sideEffect: Flow<OnboardingSideEffect>,
    onNavigateToLogin: () -> Unit,
) {
    val currentOnNavigateToLogin by rememberUpdatedState(newValue = onNavigateToLogin)

    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                OnboardingSideEffect.NavigateToLogin -> currentOnNavigateToLogin()
            }
        }
    }
}
