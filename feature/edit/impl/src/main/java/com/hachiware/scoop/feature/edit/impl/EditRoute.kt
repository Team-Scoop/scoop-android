package com.hachiware.scoop.feature.edit.impl

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.edit.api.EditKey
import com.hachiware.scoop.feature.edit.impl.component.StickerLayerCallbacks
import com.hachiware.scoop.feature.edit.impl.contract.EditMode
import com.hachiware.scoop.feature.edit.impl.contract.EditSideEffect
import kotlinx.coroutines.flow.Flow

/** 본 앱과 데모 앱이 같은 목적지와 Route를 등록한다. */
fun EntryProviderScope<NavKey>.registerEditScreen(onBackClick: () -> Unit) {
    entry<EditKey> { key ->
        val viewModel = hiltViewModel<EditViewModel, EditViewModel.Factory> { factory ->
            factory.create(key = key)
        }
        EditRoute(viewModel = viewModel, onBackClick = onBackClick)
    }
}

/** 목적지의 ViewModel에서 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun EditRoute(
    viewModel: EditViewModel,
    onBackClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackSideEffect(
        sideEffect = viewModel.sideEffect,
        loadEdit = viewModel::loadEdit,
        navigateBack = onBackClick,
    )
    // 편집 기록이 없는 편집 단계의 시스템 뒤로 가기는 NavDisplay가 처리하고, 그 외에는 가로챈다.
    BackHandler(
        enabled = uiState.mode != EditMode.Editing || uiState.hasEditHistory,
        onBack = viewModel::onBackClick,
    )
    // TODO: 템플릿, 저장·공유 클릭은 이벤트를 정의해 연결한다.
    EditScreen(
        uiState = uiState,
        onBackClick = viewModel::onBackClick,
        onExitPopupDismiss = viewModel::onExitPopupDismiss,
        onExitConfirm = viewModel::onExitConfirm,
        onUndoClick = viewModel::onUndoClick,
        onRedoClick = viewModel::onRedoClick,
        onTemplateClick = {},
        onStickerClick = viewModel::onStickerToolClick,
        onNextClick = viewModel::onNextClick,
        onSavePhotoClick = {},
        onInstagramShareClick = {},
        onShareClick = {},
        onStickerCategoryClick = viewModel::onStickerCategoryClick,
        onStickerSelect = viewModel::onStickerAdd,
        stickerCallbacks = StickerLayerCallbacks(
            onGestureStart = viewModel::onStickerGestureStart,
            onTransformCommit = viewModel::onStickerTransformCommit,
            onDuplicateClick = viewModel::onStickerDuplicateClick,
            onDelete = viewModel::onStickerDelete,
            onCanvasTap = viewModel::onCanvasTap,
        ),
    )
}

@Composable
private fun TrackSideEffect(
    sideEffect: Flow<EditSideEffect>,
    loadEdit: () -> Unit,
    navigateBack: () -> Unit,
) {
    val currentNavigateBack by rememberUpdatedState(newValue = navigateBack)

    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                is EditSideEffect.LoadEdit -> loadEdit()
                is EditSideEffect.NavigateBack -> currentNavigateBack()
            }
        }
    }
}
