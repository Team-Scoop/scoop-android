package com.hachiware.scoop.feature.archive.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.archive.api.ArchiveKey
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveSideEffect
import kotlinx.coroutines.flow.Flow

/** 본 앱과 데모 앱이 보관함 탭 목적지를 등록한다. */
fun EntryProviderScope<NavKey>.registerArchiveScreen(
    onSearchClick: () -> Unit = {},
) {
    entry<ArchiveKey> {
        val viewModel = hiltViewModel<ArchiveViewModel>()
        ArchiveRoute(
            viewModel = viewModel,
            onSearchClick = onSearchClick,
        )
    }
}

/** 보관함 화면의 ViewModel 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun ArchiveRoute(
    viewModel: ArchiveViewModel,
    onSearchClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackSideEffect(sideEffect = viewModel.sideEffect)
    ArchiveScreen(
        uiState = uiState,
        onSearchClick = onSearchClick,
    )
}

@Composable
private fun TrackSideEffect(sideEffect: Flow<ArchiveSideEffect>) {
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { }
    }
}
