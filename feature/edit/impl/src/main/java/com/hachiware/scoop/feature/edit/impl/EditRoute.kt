package com.hachiware.scoop.feature.edit.impl

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.feature.edit.api.EditKey
import com.hachiware.scoop.feature.edit.impl.component.StickerLayerCallbacks
import com.hachiware.scoop.feature.edit.impl.contract.EditMode
import com.hachiware.scoop.feature.edit.impl.contract.EditSideEffect
import com.hachiware.scoop.feature.edit.impl.share.instagramStoryIntent
import com.hachiware.scoop.feature.edit.impl.share.isInstagramInstalled
import com.hachiware.scoop.feature.edit.impl.share.openInstagramInPlayStore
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
    val context = LocalContext.current
    // 인스타그램은 결과를 받는 방식의 실행을 요구한다. 돌려받는 결과는 쓰지 않는다.
    val instagramLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {}

    TrackSideEffect(
        sideEffect = viewModel.sideEffect,
        loadEdit = viewModel::loadEdit,
        loadBackgroundGradient = viewModel::loadBackgroundGradient,
        navigateBack = onBackClick,
        saveImage = viewModel::saveImage,
        openImage = { imageUri -> context.openImage(imageUri = imageUri) },
        createStoryImage = viewModel::createStoryImage,
        openInstagramStory = { imageUri ->
            instagramLauncher.openStory(imageUri = imageUri, onFail = viewModel::onShareFail)
        },
        openPlayStore = { context.openInstagramInPlayStore() },
    )
    // 편집 기록이 없는 편집 단계의 시스템 뒤로 가기는 NavDisplay가 처리하고, 그 외에는 가로챈다.
    BackHandler(
        enabled = uiState.mode != EditMode.Editing || uiState.hasEditHistory,
        onBack = viewModel::onBackClick,
    )
    // TODO: 템플릿, 공유 클릭은 이벤트를 정의해 연결한다.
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
        onSavePhotoClick = viewModel::onSavePhotoClick,
        onSaveResultDismiss = viewModel::onSaveResultDismiss,
        onOpenSavedImageClick = viewModel::onOpenSavedImageClick,
        onInstagramShareClick = {
            viewModel.onInstagramShareClick(isInstagramInstalled = context.isInstagramInstalled())
        },
        onInstagramPopupDismiss = viewModel::onInstagramPopupDismiss,
        onPlayStoreClick = viewModel::onPlayStoreClick,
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
    loadBackgroundGradient: (imageUri: String) -> Unit,
    navigateBack: () -> Unit,
    saveImage: (imageUri: String, stickers: List<PlacedSticker>) -> Unit,
    openImage: (imageUri: String) -> Unit,
    createStoryImage: (imageUri: String, stickers: List<PlacedSticker>) -> Unit,
    openInstagramStory: (imageUri: String) -> Unit,
    openPlayStore: () -> Unit,
) {
    val currentNavigateBack by rememberUpdatedState(newValue = navigateBack)
    val currentOpenImage by rememberUpdatedState(newValue = openImage)
    val currentOpenInstagramStory by rememberUpdatedState(newValue = openInstagramStory)
    val currentOpenPlayStore by rememberUpdatedState(newValue = openPlayStore)

    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                is EditSideEffect.LoadEdit -> loadEdit()
                is EditSideEffect.LoadBackgroundGradient -> loadBackgroundGradient(effect.imageUri)
                is EditSideEffect.NavigateBack -> currentNavigateBack()
                is EditSideEffect.SaveImage -> saveImage(effect.imageUri, effect.stickers)
                is EditSideEffect.OpenImage -> currentOpenImage(effect.imageUri)
                is EditSideEffect.CreateStoryImage -> createStoryImage(
                    effect.imageUri,
                    effect.stickers
                )

                is EditSideEffect.OpenInstagramStory -> currentOpenInstagramStory(effect.imageUri)
                is EditSideEffect.OpenPlayStore -> currentOpenPlayStore()
            }
        }
    }
}

/** 인스타그램 스토리 작성 화면을 연다. 열 수 없으면 [onFail]을 호출한다. */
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
            instagramStoryIntent(
                imageUri = imageUri,
                facebookAppId = BuildConfig.FACEBOOK_APP_ID
            )
        )
    } catch (exception: ActivityNotFoundException) {
        Log.w("EditRoute", "인스타그램 스토리를 열지 못했다.", exception)
        onFail()
    }
}

/** 저장한 JPG를 보는 앱을 연다. 열 수 있는 앱이 없으면 아무것도 하지 않는다. */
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
