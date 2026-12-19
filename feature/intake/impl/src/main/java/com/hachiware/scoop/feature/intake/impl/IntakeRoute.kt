package com.hachiware.scoop.feature.intake.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.intake.api.IntakeKey
import com.hachiware.scoop.feature.intake.impl.contract.IntakeSideEffect
import kotlinx.coroutines.flow.Flow

/** 본 앱과 데모 앱이 같은 목적지와 Route를 등록한다. */
fun EntryProviderScope<NavKey>.registerIntakeScreen(onBackClick: () -> Unit) {
    entry<IntakeKey> {
        val viewModel = hiltViewModel<IntakeViewModel>()
        IntakeRoute(viewModel = viewModel, onBackClick = onBackClick)
    }
}

/** 목적지의 ViewModel에서 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun IntakeRoute(
    viewModel: IntakeViewModel,
    onBackClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackSideEffect(
        sideEffect = viewModel.sideEffect,
        navigateToBack = onBackClick,
    )
    IntakeScreen(uiState = uiState, sendEvent = viewModel::sendEvent)
}

@Composable
private fun TrackSideEffect(
    sideEffect: Flow<IntakeSideEffect>,
    navigateToBack: () -> Unit,
) {
    LaunchedEffect(key1 = sideEffect, key2 = navigateToBack) {
        sideEffect.collect { effect ->
            when (effect) {
                IntakeSideEffect.NavigateToBack -> navigateToBack()
            }
        }
    }
}
