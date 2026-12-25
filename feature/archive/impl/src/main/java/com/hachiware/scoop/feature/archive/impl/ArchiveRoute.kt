package com.hachiware.scoop.feature.archive.impl

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.hachiware.scoop.feature.archive.api.ArchiveKey
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveSideEffect
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

private const val TopBarTitleFadeMillis = 250

/**
 * 본 앱과 데모 앱이 보관함 탭 목적지를 등록한다.
 *
 * @param onUseStickerClick 고른 사진에 스티커를 올려 꾸미려 할 때 호출한다. 스티커는 이미지 파일 경로로 넘긴다.
 */
fun EntryProviderScope<NavKey>.registerArchiveScreen(
    onUseStickerClick: (imageUri: String, stickerImagePath: String) -> Unit,
    onBottomBarVisibilityChange: (Boolean) -> Unit = {},
) {
    entry<ArchiveKey> {
        val viewModel = hiltViewModel<ArchiveViewModel>()
        ArchiveRoute(
            viewModel = viewModel,
            onUseStickerClick = onUseStickerClick,
            onBottomBarVisibilityChange = onBottomBarVisibilityChange,
        )
    }
}

/** 보관함 화면의 ViewModel 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun ArchiveRoute(
    viewModel: ArchiveViewModel,
    onUseStickerClick: (imageUri: String, stickerImagePath: String) -> Unit,
    onBottomBarVisibilityChange: (Boolean) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(key1 = uiState.isSelectionMode) {
        onBottomBarVisibilityChange(!uiState.isSelectionMode)
    }

    // 화면이 들어올 때 0에서 1로 바뀌며 상단 바의 로고를 '보관함' 제목으로 바꾼다.
    val topBarTitleProgress = LocalNavAnimatedContentScope.current.transition.animateFloat(
        transitionSpec = { tween(durationMillis = TopBarTitleFadeMillis, easing = LinearEasing) },
        label = "ArchiveTopBarTitleProgress",
    ) { state -> if (state == EnterExitState.PreEnter) 0f else 1f }

    BackHandler(enabled = uiState.isSelectionMode, onBack = viewModel::onSelectionCancel)

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    // 사진을 고르는 동안 프로세스가 다시 만들어져도 꾸미려던 스티커를 잃지 않게 저장한다.
    var pendingStickerPath by rememberSaveable { mutableStateOf<String?>(value = null) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            val stickerPath = pendingStickerPath
            if (uri != null && stickerPath != null) {
                viewModel.onPreviewDismiss()
                onUseStickerClick(uri.toString(), stickerPath)
            }
        },
    )

    TrackSideEffect(sideEffect = viewModel.sideEffect)
    ArchiveScreen(
        uiState = uiState,
        topBarTitleProgress = { topBarTitleProgress.value },
        onTabClick = viewModel::onTabClick,
        onStickerFilterClick = viewModel::onStickerFilterClick,
        onSortClick = viewModel::onSortClick,
        onItemClick = viewModel::onItemClick,
        onItemLongClick = viewModel::onItemLongClick,
        onPreviewDismiss = viewModel::onPreviewDismiss,
        onStickerCopyClick = { sticker ->
            coroutineScope.launch { copyStickerToClipboard(context = context, sticker = sticker) }
        },
        onStickerUseClick = { sticker ->
            coroutineScope.launch {
                val stickerFile = stickerImageFile(context = context, sticker = sticker) ?: return@launch
                pendingStickerPath = stickerFile.absolutePath
                photoPicker.launch(
                    input = PickVisualMediaRequest(
                        mediaType = ActivityResultContracts.PickVisualMedia.ImageOnly,
                    ),
                )
            }
        },
        onSelectAllClick = viewModel::onSelectAllClick,
        onSelectionCancel = viewModel::onSelectionCancel,
        onDeleteClick = viewModel::onDeleteClick,
        onDeleteDismiss = viewModel::onDeleteDismiss,
        onDeleteConfirm = viewModel::onDeleteConfirm,
        onDeleteUndo = viewModel::onDeleteUndo,
    )
}

@Composable
private fun TrackSideEffect(sideEffect: Flow<ArchiveSideEffect>) {
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { }
    }
}
