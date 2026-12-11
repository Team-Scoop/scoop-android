package com.hachiware.scoop.feature.sample.impl

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.sample.api.SampleKey
import com.hachiware.scoop.feature.sample.impl.contract.SampleSideEffect
import kotlinx.coroutines.flow.Flow

/** 본 앱과 데모 앱이 같은 목적지와 Route를 등록한다. */
fun EntryProviderScope<NavKey>.registerSampleScreen(onClickBack: () -> Unit) {
    entry<SampleKey> { key ->
        val viewModel = hiltViewModel<SampleViewModel, SampleViewModel.Factory> { factory ->
            factory.create(key = key)
        }
        SampleRoute(viewModel = viewModel, onClickBack = onClickBack)
    }
}

/** 목적지의 ViewModel에서 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun SampleRoute(
    viewModel: SampleViewModel,
    onClickBack: () -> Unit,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackSideEffect(
        sideEffect = viewModel.sideEffect,
        navigateToBack = onClickBack,
        loadSample = viewModel::loadSample,
        showToast = { message -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show() },
    )
    SampleScreen(uiState = uiState, sendEvent = viewModel::sendEvent)
}

@Composable
private fun TrackSideEffect(
    sideEffect: Flow<SampleSideEffect>,
    navigateToBack: () -> Unit,
    loadSample: () -> Unit,
    showToast: (String) -> Unit,
) {
    LaunchedEffect(sideEffect, navigateToBack, loadSample, showToast) {
        sideEffect.collect { effect ->
            when (effect) {
                SampleSideEffect.NavigateToBack -> navigateToBack()
                is SampleSideEffect.LoadSample -> loadSample()
                is SampleSideEffect.ShowToast -> showToast(effect.message)
            }
        }
    }
}
