package com.hachiware.scoop.feature.edit.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.edit.api.EditKey
import com.hachiware.scoop.feature.edit.impl.contract.EditSideEffect
import kotlinx.coroutines.flow.Flow

/** 본 앱과 데모 앱이 같은 목적지와 Route를 등록한다. */
fun EntryProviderScope<NavKey>.registerEditScreen() {
    entry<EditKey> { key ->
        val viewModel = hiltViewModel<EditViewModel, EditViewModel.Factory> { factory ->
            factory.create(key = key)
        }
        EditRoute(viewModel = viewModel)
    }
}

/** 목적지의 ViewModel에서 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun EditRoute(viewModel: EditViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackSideEffect(sideEffect = viewModel.sideEffect, loadEdit = viewModel::loadEdit)
    EditScreen(uiState = uiState)
}

@Composable
private fun TrackSideEffect(
    sideEffect: Flow<EditSideEffect>,
    loadEdit: () -> Unit,
) {
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                is EditSideEffect.LoadEdit -> loadEdit()
            }
        }
    }
}
