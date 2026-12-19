package com.hachiware.scoop.feature.home.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.home.api.HomeKey
import com.hachiware.scoop.feature.home.impl.contract.HomeSideEffect
import kotlinx.coroutines.flow.Flow

/** 본 앱과 데모 앱이 홈 탭 목적지를 등록한다. */
fun EntryProviderScope<NavKey>.registerHomeScreen(
    onSearchClick: () -> Unit = {},
    onSwipeUpTrigger: (() -> Unit)? = null,
    onBottomBarVisibilityChange: (Boolean) -> Unit = {},
) {
    entry<HomeKey> {
        val viewModel = hiltViewModel<HomeViewModel>()
        HomeRoute(
            viewModel = viewModel,
            onSearchClick = onSearchClick,
            onSwipeUpTrigger = onSwipeUpTrigger,
            onBottomBarVisibilityChange = onBottomBarVisibilityChange,
        )
    }
}

/** 홈 화면의 ViewModel 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun HomeRoute(
    viewModel: HomeViewModel,
    onSearchClick: () -> Unit,
    onSwipeUpTrigger: (() -> Unit)? = null,
    onBottomBarVisibilityChange: (Boolean) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(key1 = uiState.isTemplateSelectorVisible) {
        onBottomBarVisibilityChange(!uiState.isTemplateSelectorVisible)
    }
    DisposableEffect(key1 = Unit) {
        onDispose {
            onBottomBarVisibilityChange(true)
        }
    }

    TrackSideEffect(sideEffect = viewModel.sideEffect)
    HomeScreen(
        uiState = uiState,
        onSearchClick = onSearchClick,
        onSwipeUpTrigger = {
            viewModel.onMoveToNextSection()
            onSwipeUpTrigger?.invoke()
        },
        onSwipeDownTrigger = viewModel::onMoveToPreviousSection,
        onTemplateLabelClick = viewModel::onOpenTemplateSelector,
        onDismissTemplateSelector = viewModel::onDismissTemplateSelector,
        onToggleTemplateSelectorSection = viewModel::onToggleTemplateSelectorSection,
        onConfirmTemplateSelection = viewModel::onConfirmTemplateSelection,
    )
}

@Composable
private fun TrackSideEffect(sideEffect: Flow<HomeSideEffect>) {
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { }
    }
}
