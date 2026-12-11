package com.hachiware.scoop.feature.sticker.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.sticker.api.StickerKey
import com.hachiware.scoop.feature.sticker.api.StickerTabListKey
import com.hachiware.scoop.feature.sticker.impl.contract.StickerSideEffect
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabListSideEffect
import kotlinx.coroutines.flow.Flow

/** 본 앱과 데모 앱이 스티커 탭과 상세 목록 목적지를 함께 등록한다. */
fun EntryProviderScope<NavKey>.registerStickerScreen(
    onCategoryClick: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    onTemplateClick: (String) -> Unit = {},
) {
    entry<StickerKey> {
        val viewModel = hiltViewModel<StickerViewModel>()
        StickerRoute(
            viewModel = viewModel,
            onCategoryClick = onCategoryClick,
        )
    }

    entry<StickerTabListKey> { key ->
        val viewModel = hiltViewModel<StickerTabListViewModel, StickerTabListViewModel.Factory> { factory ->
            factory.create(key = key)
        }
        StickerTabListRoute(
            viewModel = viewModel,
            onBackClick = onBackClick,
            onTemplateClick = onTemplateClick,
        )
    }
}

/** 스티커 화면의 ViewModel 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun StickerRoute(
    viewModel: StickerViewModel,
    onCategoryClick: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackSideEffect(sideEffect = viewModel.sideEffect)
    StickerScreen(
        uiState = uiState,
        onCategoryFocused = viewModel::onCategoryFocused,
        onCategoryClick = onCategoryClick,
    )
}

/** 스티커 템플릿 상세 목록 화면의 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun StickerTabListRoute(
    viewModel: StickerTabListViewModel,
    onBackClick: () -> Unit,
    onTemplateClick: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackTabListSideEffect(sideEffect = viewModel.sideEffect)
    StickerTabListScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onTemplateClick = onTemplateClick,
    )
}

@Composable
private fun TrackSideEffect(sideEffect: Flow<StickerSideEffect>) {
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { }
    }
}

@Composable
private fun TrackTabListSideEffect(sideEffect: Flow<StickerTabListSideEffect>) {
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { }
    }
}
