package com.hachiware.scoop.feature.sample.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.sample.api.SampleKey
import com.hachiware.scoop.feature.sample.impl.contract.SampleSideEffect
import kotlinx.coroutines.flow.Flow

/** 본 앱과 데모 앱이 같은 목적지와 Route를 등록한다. */
fun EntryProviderScope<NavKey>.registerSampleScreen() {
    entry<SampleKey> { key ->
        val viewModel = hiltViewModel<SampleViewModel, SampleViewModel.Factory> { factory ->
            factory.create(key = key)
        }
        SampleRoute(viewModel = viewModel)
    }
}

/** 목적지의 ViewModel에서 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun SampleRoute(viewModel: SampleViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackSideEffect(sideEffect = viewModel.sideEffect, loadSample = viewModel::loadSample)
    SampleScreen(uiState = uiState)
}

@Composable
private fun TrackSideEffect(
    sideEffect: Flow<SampleSideEffect>,
    loadSample: () -> Unit,
) {
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                is SampleSideEffect.LoadSample -> loadSample()
            }
        }
    }
}
