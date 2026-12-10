package com.hachiware.scoop.feature.sticker.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.sticker.api.StickerKey
import com.hachiware.scoop.feature.sticker.impl.contract.StickerSideEffect
import kotlinx.coroutines.flow.Flow

/** 본 앱과 데모 앱이 같은 목적지와 Route를 등록한다. */
fun EntryProviderScope<NavKey>.registerStickerScreen() {
    entry<StickerKey> {
        val viewModel = hiltViewModel<StickerViewModel>()
        StickerRoute(viewModel = viewModel)
    }
}

/** 스티커 화면의 ViewModel 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun StickerRoute(viewModel: StickerViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackSideEffect(sideEffect = viewModel.sideEffect)
    StickerScreen(
        uiState = uiState,
        onCategoryFocused = viewModel::onCategoryFocused,
    )
}

@Composable
private fun TrackSideEffect(sideEffect: Flow<StickerSideEffect>) {
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { }
    }
}
