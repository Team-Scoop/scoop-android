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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.hachiware.scoop.domain.archive.model.ArchiveSortOrder
import com.hachiware.scoop.domain.sticker.model.Usage
import com.hachiware.scoop.feature.archive.api.ArchiveKey
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerItem
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveDeletion
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveSideEffect
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveStickerUse
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveTab
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

private const val TopBarTitleFadeMillis = 250

/**
 * 본 앱과 데모 앱이 보관함 탭 목적지를 등록한다.
 *
 * @param onUseStickersClick 고른 사진에 스티커나 템플릿의 스티커들을 올려 꾸미려 할 때 호출한다.
 * 스티커는 리소스 ID나 이미지 파일 경로로 넘긴다.
 * @param onStickerImagePicked 나만의 스티커로 만들 사진을 고르면 호출한다. 누끼와 저장은 고른 사진을 받는 화면이 맡는다.
 */
fun EntryProviderScope<NavKey>.registerArchiveScreen(
    onUseStickersClick: (imageUri: String, sources: List<ArchiveStickerSource>) -> Unit,
    onStickerImagePicked: (imageUri: String) -> Unit,
    onBottomBarVisibilityChange: (Boolean) -> Unit = {},
) {
    entry<ArchiveKey> {
        val viewModel = hiltViewModel<ArchiveViewModel>()
        ArchiveRoute(
            viewModel = viewModel,
            onUseStickersClick = onUseStickersClick,
            onStickerImagePicked = onStickerImagePicked,
            onBottomBarVisibilityChange = onBottomBarVisibilityChange,
        )
    }
}

/** 보관함 화면의 ViewModel 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun ArchiveRoute(
    viewModel: ArchiveViewModel,
    onUseStickersClick: (imageUri: String, sources: List<ArchiveStickerSource>) -> Unit,
    onStickerImagePicked: (imageUri: String) -> Unit,
    onBottomBarVisibilityChange: (Boolean) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleStartEffect(key1 = viewModel) {
        viewModel.onVisibilityChange(isVisible = true)
        onStopOrDispose { viewModel.onVisibilityChange(isVisible = false) }
    }

    LaunchedEffect(key1 = uiState.isBottomBarVisible) {
        onBottomBarVisibilityChange(uiState.isBottomBarVisible)
    }

    // 화면이 들어올 때 0에서 1로 바뀌며 상단 바의 로고를 '보관함' 제목으로 바꾼다.
    val topBarTitleProgress = LocalNavAnimatedContentScope.current.transition.animateFloat(
        transitionSpec = { tween(durationMillis = TopBarTitleFadeMillis, easing = LinearEasing) },
        label = "ArchiveTopBarTitleProgress",
    ) { state -> if (state == EnterExitState.PreEnter) 0f else 1f }

    BackHandler(enabled = uiState.isSelectionMode, onBack = viewModel::onSelectionCancel)
    BackHandler(
        enabled = uiState.openTemplateKey != null,
        onBack = viewModel::onTemplateDetailClose
    )

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    // 사진을 고르는 동안 프로세스가 다시 만들어져도 꾸미려던 스티커를 잃지 않게 저장한다.
    var pendingSources by rememberSaveable { mutableStateOf<List<String>>(value = emptyList()) }
    var pendingUsage by rememberSaveable { mutableStateOf<Usage?>(value = null) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            viewModel.onPhotoPickerClose()
            val values = pendingSources
            val usage = pendingUsage
            pendingSources = emptyList()
            pendingUsage = null
            if (uri != null && values.isNotEmpty()) {
                val sources = values.mapNotNull { value ->
                    stickerSource(value = value, packageName = context.packageName)
                }
                if (sources.size != values.size) {
                    viewModel.onStickerPreparationFail()
                } else {
                    usage?.let(viewModel::onUsed)
                    viewModel.onPreviewDismiss()
                    onUseStickersClick(uri.toString(), sources)
                }
            }
        },
    )

    val newStickerPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            viewModel.onPhotoPickerClose()
            uri?.let { onStickerImagePicked(it.toString()) }
        },
    )

    // 미리보기나 상세를 닫으면 상태가 바뀌어 준비도 함께 취소된다.
    val preparing = uiState.stickerUse as? ArchiveStickerUse.Preparing
    LaunchedEffect(key1 = preparing) {
        if (preparing == null) return@LaunchedEffect
        val values = preparing.stickers
            .map { sticker -> async { prepareStickerValue(context = context, sticker = sticker) } }
            .awaitAll()
        // 목록 갱신으로 닫힌 직후에는 재구성 전에 준비가 끝날 수 있다.
        if (viewModel.uiState.value.stickerUse != preparing) return@LaunchedEffect
        if (values.any { value -> value == null }) {
            viewModel.onStickerPreparationFail()
            return@LaunchedEffect
        }
        pendingSources = values.filterNotNull()
        pendingUsage = preparing.usage
        viewModel.onStickersPrepared()
        photoPicker.launch(
            input = PickVisualMediaRequest(
                mediaType = ActivityResultContracts.PickVisualMedia.ImageOnly,
            ),
        )
    }

    TrackSideEffect(
        sideEffect = viewModel.sideEffect,
        launchStickerPhotoPicker = {
            newStickerPhotoPicker.launch(
                input = PickVisualMediaRequest(
                    mediaType = ActivityResultContracts.PickVisualMedia.ImageOnly,
                ),
            )
        },
        saveSortOrder = viewModel::saveSortOrder,
        scheduleRemoval = viewModel::scheduleRemoval,
        cancelRemoval = viewModel::cancelRemoval,
        deleteMyStickers = viewModel::deleteStickersPermanently,
        scheduleCopiedToastExpiry = viewModel::scheduleCopiedToastExpiry,
        scheduleStickerFailureExpiry = viewModel::scheduleStickerFailureExpiry,
    )
    ArchiveScreen(
        uiState = uiState,
        topBarTitleProgress = { topBarTitleProgress.value },
        onTabClick = viewModel::onTabClick,
        onStickerFilterClick = viewModel::onStickerFilterClick,
        onSortClick = viewModel::onSortClick,
        onSortOrderSelect = viewModel::onSortOrderSelect,
        onSortDismiss = viewModel::onSortDismiss,
        onItemClick = viewModel::onItemClick,
        onItemLongClick = viewModel::onItemLongClick,
        onPreviewDismiss = viewModel::onPreviewDismiss,
        onStickerCopyClick = { sticker, usage ->
            coroutineScope.launch {
                if (copyStickerToClipboard(context = context, sticker = sticker)) {
                    viewModel.onUsed(usage = usage)
                    viewModel.onStickerCopied()
                }
            }
        },
        onStickerUseClick = { sticker, usage ->
            viewModel.onStickerUseClick(stickers = listOf(element = sticker), usage = usage)
        },
        onCreateStickerClick = viewModel::onCreateStickerClick,
        onTemplateDetailClose = viewModel::onTemplateDetailClose,
        onTemplateUseClick = { templateId, stickers ->
            viewModel.onStickerUseClick(
                stickers = stickers.map { sticker ->
                    ArchiveStickerItem(
                        key = "template_sticker_${sticker.id}",
                        imageModel = sticker.imageUrl,
                        contentDescription = sticker.name,
                    )
                },
                usage = Usage.Template(
                    templateId = templateId,
                    stickerIds = stickers.map { sticker -> sticker.id }.toSet(),
                ),
            )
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
private fun TrackSideEffect(
    sideEffect: Flow<ArchiveSideEffect>,
    launchStickerPhotoPicker: () -> Unit,
    saveSortOrder: (tab: ArchiveTab, sortOrder: ArchiveSortOrder) -> Unit,
    scheduleRemoval: (deletion: ArchiveDeletion) -> Unit,
    cancelRemoval: (deletionId: Int) -> Unit,
    deleteMyStickers: (keys: Set<String>) -> Unit,
    scheduleCopiedToastExpiry: () -> Unit,
    scheduleStickerFailureExpiry: () -> Unit,
) {
    val currentLaunchStickerPhotoPicker by rememberUpdatedState(newValue = launchStickerPhotoPicker)

    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                ArchiveSideEffect.LaunchStickerPhotoPicker -> currentLaunchStickerPhotoPicker()
                is ArchiveSideEffect.SaveSortOrder -> saveSortOrder(effect.tab, effect.sortOrder)
                is ArchiveSideEffect.ScheduleRemoval -> scheduleRemoval(effect.deletion)
                is ArchiveSideEffect.CancelRemoval -> cancelRemoval(effect.deletionId)
                is ArchiveSideEffect.DeleteMyStickers -> deleteMyStickers(effect.keys)
                ArchiveSideEffect.ScheduleCopiedToastExpiry -> scheduleCopiedToastExpiry()
                ArchiveSideEffect.ScheduleStickerFailureExpiry -> scheduleStickerFailureExpiry()
            }
        }
    }
}
