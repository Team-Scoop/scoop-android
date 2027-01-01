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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.core.designsystem.component.ScoopToastType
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
    onBannerClick: (Long, String, String, String) -> Unit = { _, _, _, _ -> },
    onBackClick: () -> Unit = {},
    onStickerClick: (Long, String, String) -> Unit = { _, _, _ -> },
    onUseInTemplateClick: (String, List<String>) -> Unit = { _, _ -> },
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
            onStickerClick = onStickerClick,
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
    onBannerClick: (Long, String, String, String) -> Unit = { _, _, _, _ -> },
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
    onStickerClick: (Long, String, String) -> Unit,
    onUseInTemplateClick: (String, List<String>) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingStickerUrls by rememberSaveable { mutableStateOf<List<String>>(value = emptyList()) }
    var pendingStickerIds by rememberSaveable { mutableStateOf<List<Long>>(value = emptyList()) }
    var snackbarTrigger by remember { mutableIntStateOf(value = 0) }
    var saveSnackbarMessage by remember { mutableStateOf<String?>(value = null) }
    var saveSnackbarType by remember { mutableStateOf(value = ScoopToastType.Success) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onUseInTemplateClick(uri.toString(), pendingStickerUrls)
                if (pendingStickerUrls.isNotEmpty()) {
                    viewModel.onTemplateUsed(stickerIds = pendingStickerIds.toSet())
                }
            }
            pendingStickerUrls = emptyList()
            pendingStickerIds = emptyList()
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
        onShowBookmarkSnackbar = { message, isSaved ->
            saveSnackbarMessage = message
            saveSnackbarType = if (isSaved) ScoopToastType.Success else ScoopToastType.Cancel
            snackbarTrigger++
        },
    )
    HomeTabTemplateDetailScreen(
        uiState = uiState,
        onCloseClick = onCloseClick,
        onStickerClick = onStickerClick,
        onBookmarkClick = viewModel::onBookmarkClick,
        onUseInTemplateClick = {
            val stickers = uiState.stickers.filter { sticker -> sticker.stickerUrl.isNotBlank() }
            pendingStickerUrls = stickers.map { sticker -> sticker.stickerUrl }
            pendingStickerIds = stickers.map { sticker -> sticker.id }
            photoPicker.launch(
                input = PickVisualMediaRequest(
                    mediaType = ActivityResultContracts.PickVisualMedia.ImageOnly,
                ),
            )
        },
        saveSnackbarMessage = saveSnackbarMessage,
        saveSnackbarType = saveSnackbarType,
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
    onShowBookmarkSnackbar: (String, Boolean) -> Unit,
) {
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                is HomeTabTemplateDetailSideEffect.ShowBookmarkSnackbar -> {
                    onShowBookmarkSnackbar(effect.message, effect.isSaved)
                }
            }
        }
    }
}
