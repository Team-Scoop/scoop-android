package com.hachiware.scoop.feature.home.impl

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.home.api.HomeKey
import com.hachiware.scoop.feature.home.api.HomeTabTemplateDetailKey
import com.hachiware.scoop.feature.home.impl.contract.HomeSideEffect
import com.hachiware.scoop.feature.home.impl.contract.HomeTabTemplateDetailSideEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

private const val SaveSnackbarDurationMillis = 2500L

/** 본 앱과 데모 앱이 홈 탭과 홈 템플릿 상세 목적지를 함께 등록한다. */
fun EntryProviderScope<NavKey>.registerHomeScreen(
    onMyPageClick: () -> Unit,
    onSwipeUpTrigger: (() -> Unit)? = null,
    onBottomBarVisibilityChange: (Boolean) -> Unit = {},
    onBannerClick: (String, String, String) -> Unit = { _, _, _ -> },
    onBackClick: () -> Unit = {},
    onUseInTemplateClick: (String, List<Int>) -> Unit = { _, _ -> },
    detailMetadata: Map<String, Any> = emptyMap(),
) {
    entry<HomeKey> {
        val viewModel = hiltViewModel<HomeViewModel>()
        HomeRoute(
            viewModel = viewModel,
            onMyPageClick = onMyPageClick,
            onSwipeUpTrigger = onSwipeUpTrigger,
            onBottomBarVisibilityChange = onBottomBarVisibilityChange,
            onBannerClick = onBannerClick,
        )
    }

    entry<HomeTabTemplateDetailKey>(
        metadata = detailMetadata,
    ) { key ->
        val viewModel = hiltViewModel<HomeTabTemplateDetailViewModel, HomeTabTemplateDetailViewModel.Factory> { factory ->
            factory.create(key = key)
        }
        HomeTabTemplateDetailRoute(
            viewModel = viewModel,
            onCloseClick = onBackClick,
            onUseInTemplateClick = onUseInTemplateClick,
        )
    }
}

/** 홈 화면의 ViewModel 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun HomeRoute(
    viewModel: HomeViewModel,
    onMyPageClick: () -> Unit,
    onSwipeUpTrigger: (() -> Unit)? = null,
    onBottomBarVisibilityChange: (Boolean) -> Unit = {},
    onBannerClick: (String, String, String) -> Unit = { _, _, _ -> },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(key1 = uiState.isTemplateSelectorVisible) {
        onBottomBarVisibilityChange(!uiState.isTemplateSelectorVisible)
    }

    TrackSideEffect(sideEffect = viewModel.sideEffect, onMyPageClick = onMyPageClick)
    HomeScreen(
        uiState = uiState,
        onMyPageClick = viewModel::onMyPageClick,
        onSwipeUpTrigger = {
            viewModel.onMoveToNextSection()
            onSwipeUpTrigger?.invoke()
        },
        onSwipeDownTrigger = viewModel::onMoveToPreviousSection,
        onTemplateLabelClick = viewModel::onOpenTemplateSelector,
        onDismissTemplateSelector = viewModel::onDismissTemplateSelector,
        onToggleTemplateSelectorSection = viewModel::onToggleTemplateSelectorSection,
        onConfirmTemplateSelection = viewModel::onConfirmTemplateSelection,
        onBannerClick = onBannerClick,
    )
}

/** 홈 탭 템플릿 상세 오버레이 화면의 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun HomeTabTemplateDetailRoute(
    viewModel: HomeTabTemplateDetailViewModel,
    onCloseClick: () -> Unit,
    onUseInTemplateClick: (String, List<Int>) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingStickerResIds by remember { mutableStateOf<List<Int>>(value = emptyList()) }
    var snackbarTrigger by remember { mutableIntStateOf(value = 0) }
    var saveSnackbarMessage by remember { mutableStateOf<String?>(value = null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onUseInTemplateClick(uri.toString(), pendingStickerResIds)
            }
        },
    )

    LaunchedEffect(key1 = snackbarTrigger) {
        if (snackbarTrigger > 0) {
            delay(timeMillis = SaveSnackbarDurationMillis)
            saveSnackbarMessage = null
        }
    }

    TrackTemplateDetailSideEffect(
        sideEffect = viewModel.sideEffect,
        onShowSaveSnackbar = { message ->
            saveSnackbarMessage = message
            snackbarTrigger++
        },
    )
    HomeTabTemplateDetailScreen(
        uiState = uiState,
        onCloseClick = onCloseClick,
        onStickerClick = viewModel::onStickerClick,
        onHeartClick = viewModel::onHeartClick,
        onUseInTemplateClick = { imageResIds ->
            pendingStickerResIds = imageResIds
            photoPicker.launch(
                input = PickVisualMediaRequest(
                    mediaType = ActivityResultContracts.PickVisualMedia.ImageOnly,
                ),
            )
        },
        saveSnackbarMessage = saveSnackbarMessage,
    )
}

@Composable
private fun TrackSideEffect(sideEffect: Flow<HomeSideEffect>, onMyPageClick: () -> Unit) {
    LaunchedEffect(key1 = sideEffect, key2 = onMyPageClick) {
        sideEffect.collect { effect ->
            when (effect) {
                HomeSideEffect.NavigateToMyPage -> onMyPageClick()
            }
        }
    }
}

@Composable
private fun TrackTemplateDetailSideEffect(
    sideEffect: Flow<HomeTabTemplateDetailSideEffect>,
    onShowSaveSnackbar: (String) -> Unit,
) {
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                is HomeTabTemplateDetailSideEffect.ShowSaveSnackbar -> {
                    onShowSaveSnackbar(effect.message)
                }
            }
        }
    }
}
