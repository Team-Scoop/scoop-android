package com.hachiware.scoop.feature.edit.impl

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.domain.sticker.model.Usage
import com.hachiware.scoop.feature.edit.api.EditKey
import com.hachiware.scoop.feature.edit.impl.canvas.StickerLayerCallbacks
import com.hachiware.scoop.feature.edit.impl.contract.EditMode
import com.hachiware.scoop.feature.edit.impl.contract.EditSideEffect
import com.hachiware.scoop.feature.edit.impl.contract.RemoteStickerRequest
import com.hachiware.scoop.feature.edit.impl.export.EditExport
import com.hachiware.scoop.feature.edit.impl.share.instagramStoryIntent
import com.hachiware.scoop.feature.edit.impl.share.isInstagramInstalled
import com.hachiware.scoop.feature.edit.impl.share.openInstagramInPlayStore
import com.hachiware.scoop.feature.edit.impl.share.openShareSheet
import kotlinx.coroutines.flow.Flow

fun EntryProviderScope<NavKey>.registerEditScreen(
    onBackClick: () -> Unit,
    onStickerImagePicked: (imageUri: String) -> Unit,
) {
    entry<EditKey> { key ->
        val viewModel = hiltViewModel<EditViewModel, EditViewModel.Factory> { factory ->
            factory.create(key = key)
        }
        EditRoute(
            viewModel = viewModel,
            onBackClick = onBackClick,
            onStickerImagePicked = onStickerImagePicked,
        )
    }
}

@Composable
internal fun EditRoute(
    viewModel: EditViewModel,
    onBackClick: () -> Unit,
    onStickerImagePicked: (imageUri: String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LifecycleStartEffect(key1 = viewModel) {
        viewModel.onVisibilityChange(isVisible = true)
        onStopOrDispose { viewModel.onVisibilityChange(isVisible = false) }
    }

    // 인스타그램은 결과를 받는 방식의 실행을 요구한다. 돌려받는 결과는 쓰지 않는다.
    val instagramLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {}

    // 새 스티커를 만들 사진을 여기서 고르고, 누끼와 저장은 고른 사진을 받는 화면이 맡는다.
    val stickerPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let { onStickerImagePicked(it.toString()) } },
    )

    TrackSideEffect(
        sideEffect = viewModel.sideEffect,
        loadEdit = viewModel::loadEdit,
        observeMyStickers = viewModel::observeMyStickers,
        loadPhotoColors = viewModel::loadPhotoColors,
        loadTemplateStickers = viewModel::loadTemplateStickers,
        cancelTemplateStickers = viewModel::cancelTemplateStickers,
        loadRemoteSticker = viewModel::loadRemoteSticker,
        cancelRemoteStickers = viewModel::cancelRemoteStickers,
        recordStickerUsage = viewModel::recordStickerUsage,
        recordTemplateUsage = viewModel::recordTemplateUsage,
        navigateBack = onBackClick,
        saveImage = viewModel::saveImage,
        openImage = { imageUri -> context.openImage(imageUri = imageUri) },
        createStoryImage = viewModel::createStoryImage,
        createShareSheetImage = viewModel::createShareSheetImage,
        openInstagramStory = { imageUri ->
            instagramLauncher.openStory(imageUri = imageUri, onFail = viewModel::onShareFail)
        },
        openPlayStore = { context.openInstagramInPlayStore() },
        openShareSheet = { imageUri -> context.openShareSheet(imageUri = imageUri) },
    )
    // 편집 기록이 없는 편집 단계의 시스템 뒤로 가기는 NavDisplay가 처리하고, 그 외에는 가로챈다.
    BackHandler(
        enabled = uiState.mode != EditMode.Editing || uiState.hasEditHistory,
        onBack = viewModel::onBackClick,
    )
    EditScreen(
        uiState = uiState,
        onBackClick = viewModel::onBackClick,
        onExitPopupDismiss = viewModel::onExitPopupDismiss,
        onExitConfirm = viewModel::onExitConfirm,
        onUndoClick = viewModel::onUndoClick,
        onRedoClick = viewModel::onRedoClick,
        onTemplateClick = viewModel::onTemplateToolClick,
        onStickerClick = viewModel::onStickerToolClick,
        onNextClick = viewModel::onNextClick,
        onSavePhotoClick = viewModel::onSavePhotoClick,
        onSaveResultDismiss = viewModel::onSaveResultDismiss,
        onOpenSavedImageClick = viewModel::onOpenSavedImageClick,
        onInstagramShareClick = {
            viewModel.onInstagramShareClick(isInstagramInstalled = context.isInstagramInstalled())
        },
        onInstagramPopupDismiss = viewModel::onInstagramPopupDismiss,
        onPlayStoreClick = viewModel::onPlayStoreClick,
        onShareClick = viewModel::onShareClick,
        onStickerTabClick = viewModel::onStickerTabClick,
        onStickerSelect = viewModel::onStickerAdd,
        onAddStickerClick = {
            stickerPhotoPicker.launch(
                input = PickVisualMediaRequest(
                    mediaType = ActivityResultContracts.PickVisualMedia.ImageOnly,
                ),
            )
        },
        onTemplateMoodClick = viewModel::onTemplateMoodClick,
        onTemplateSelect = viewModel::onTemplateSelect,
        onOverflowWarningDismiss = viewModel::onOverflowWarningDismiss,
        stickerCallbacks = StickerLayerCallbacks(
            onGestureStart = viewModel::onStickerGestureStart,
            onTransformCommit = viewModel::onStickerTransformCommit,
            onPhotoTransformCommit = viewModel::onPhotoTransformCommit,
            onOverflow = viewModel::onStickerOverflow,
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
    observeMyStickers: () -> Unit,
    loadPhotoColors: (imageUri: String) -> Unit,
    loadTemplateStickers: (templateId: Long) -> Unit,
    cancelTemplateStickers: () -> Unit,
    loadRemoteSticker: (request: RemoteStickerRequest) -> Unit,
    cancelRemoteStickers: () -> Unit,
    recordStickerUsage: (usage: Usage) -> Unit,
    recordTemplateUsage: (templateId: Long) -> Unit,
    navigateBack: () -> Unit,
    saveImage: (export: EditExport) -> Unit,
    openImage: (imageUri: String) -> Unit,
    createStoryImage: (export: EditExport) -> Unit,
    createShareSheetImage: (export: EditExport) -> Unit,
    openInstagramStory: (imageUri: String) -> Unit,
    openPlayStore: () -> Unit,
    openShareSheet: (imageUri: String) -> Unit,
) {
    val currentNavigateBack by rememberUpdatedState(newValue = navigateBack)
    val currentOpenImage by rememberUpdatedState(newValue = openImage)
    val currentOpenInstagramStory by rememberUpdatedState(newValue = openInstagramStory)
    val currentOpenPlayStore by rememberUpdatedState(newValue = openPlayStore)
    val currentOpenShareSheet by rememberUpdatedState(newValue = openShareSheet)

    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                is EditSideEffect.LoadEdit -> loadEdit()
                is EditSideEffect.ObserveMyStickers -> observeMyStickers()
                is EditSideEffect.LoadPhotoColors -> loadPhotoColors(effect.imageUri)
                is EditSideEffect.LoadTemplateStickers -> loadTemplateStickers(effect.templateId)
                is EditSideEffect.CancelTemplateStickers -> cancelTemplateStickers()
                is EditSideEffect.LoadRemoteSticker -> loadRemoteSticker(effect.request)
                is EditSideEffect.CancelRemoteStickers -> cancelRemoteStickers()
                is EditSideEffect.RecordStickerUsage -> recordStickerUsage(effect.usage)
                is EditSideEffect.RecordTemplateUsage -> recordTemplateUsage(effect.templateId)
                is EditSideEffect.NavigateBack -> currentNavigateBack()
                is EditSideEffect.SaveImage -> saveImage(effect.export)
                is EditSideEffect.OpenImage -> currentOpenImage(effect.imageUri)
                is EditSideEffect.CreateStoryImage -> createStoryImage(effect.export)
                is EditSideEffect.CreateShareSheetImage -> createShareSheetImage(effect.export)
                is EditSideEffect.OpenInstagramStory -> currentOpenInstagramStory(effect.imageUri)
                is EditSideEffect.OpenShareSheet -> currentOpenShareSheet(effect.imageUri)
                is EditSideEffect.OpenPlayStore -> currentOpenPlayStore()
            }
        }
    }
}

private fun ActivityResultLauncher<Intent>.openStory(imageUri: String, onFail: () -> Unit) {
    // TODO: 데모데이를 앞두고 facebook.app.id가 없어도 일단 공유를 시도한다.
    //  Meta 문서상 App ID는 필수라 인스타그램이 거절할 수 있으니, 실제 App ID를 발급받으면 아래 차단을 다시 켠다.
    // if (BuildConfig.FACEBOOK_APP_ID.isBlank()) {
    //     Log.e("EditRoute", "local.properties에 facebook.app.id가 없어 인스타그램에 공유할 수 없다.")
    //     onFail()
    //     return
    // }
    try {
        launch(
            input = instagramStoryIntent(
                imageUri = imageUri,
                facebookAppId = BuildConfig.FACEBOOK_APP_ID
            )
        )
    } catch (exception: ActivityNotFoundException) {
        Log.w("EditRoute", "인스타그램 스토리를 열지 못했다.", exception)
        onFail()
    }
}

private fun Context.openImage(imageUri: String) {
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(imageUri.toUri(), "image/jpeg")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    try {
        startActivity(intent)
    } catch (exception: ActivityNotFoundException) {
        Log.w("EditRoute", "이미지를 열 앱이 없다.", exception)
    }
}
