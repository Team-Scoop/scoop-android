package com.hachiware.scoop.feature.sticker.impl

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.core.designsystem.component.ScoopToastType
import com.hachiware.scoop.feature.sticker.api.StickerCategoryDetailKey
import com.hachiware.scoop.feature.sticker.api.StickerKey
import com.hachiware.scoop.feature.sticker.api.StickerTabListKey
import com.hachiware.scoop.feature.sticker.api.StickerTabStickerDetailKey
import com.hachiware.scoop.feature.sticker.api.StickerTabTemplateDetailKey
import com.hachiware.scoop.feature.sticker.impl.contract.StickerCategoryDetailSideEffect
import com.hachiware.scoop.feature.sticker.impl.contract.StickerSideEffect
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabListSideEffect
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabStickerDetailSideEffect
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabTemplateDetailSideEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/** 본 앱과 데모 앱이 스티커 탭과 상세 목록 목적지를 함께 등록한다. */
fun EntryProviderScope<NavKey>.registerStickerScreen(
    onCategoryClick: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    onTemplateClick: (String) -> Unit = {},
    onStickerClick: (String, Int) -> Unit = { _, _ -> },
    onStickerUrlClick: (Long, String, String) -> Unit = { _, _, _ -> },
    onUseInStickerClick: (String, Int) -> Unit = { _, _ -> }, /** 선택한 사진 URI와 스티커 이미지 리소스 전달 */
    onUseInStickerUrlClick: (String, String) -> Unit = { _, _ -> }, /** 선택한 사진 URI와 원격 스티커 이미지 URL 전달 */
    onUseInTemplateClick: (String, List<Int>) -> Unit = { _, _ -> }, /** 선택한 사진 URI와 템플릿 스티커 이미지 리소스 목록 전달 */
    onStickerImagePicked: (String) -> Unit = {}, /** '내 사진으로 스티커 만들기'에서 선택한 사진 URI 전달 */
    detailMetadata: Map<String, Any> = emptyMap(),
) {
    entry<StickerKey> {
        val viewModel = hiltViewModel<StickerViewModel>()
        StickerRoute(
            viewModel = viewModel,
            onCategoryClick = onCategoryClick,
            onStickerClick = onStickerClick,
            onStickerUrlClick = onStickerUrlClick,
        )
    }

    entry<StickerCategoryDetailKey> { key ->
        val viewModel = hiltViewModel<StickerCategoryDetailViewModel, StickerCategoryDetailViewModel.Factory> { factory ->
            factory.create(key = key)
        }
        StickerCategoryDetailRoute(
            viewModel = viewModel,
            onBackClick = onBackClick,
            onStickerClick = onStickerClick,
            onStickerUrlClick = onStickerUrlClick,
            onStickerImagePicked = onStickerImagePicked,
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
            onStickerClick = onStickerClick,
        )
    }

    entry<StickerTabStickerDetailKey>(
        metadata = detailMetadata,
    ) { key ->
        val viewModel = hiltViewModel<StickerTabStickerDetailViewModel, StickerTabStickerDetailViewModel.Factory> { factory ->
            factory.create(key = key)
        }
        StickerTabStickerDetailRoute(
            viewModel = viewModel,
            onCloseClick = onBackClick,
            onUseInStickerClick = onUseInStickerClick,
            onUseInStickerUrlClick = onUseInStickerUrlClick,
        )
    }

    entry<StickerTabTemplateDetailKey>(
        metadata = detailMetadata,
    ) { key ->
        val viewModel = hiltViewModel<StickerTabTemplateDetailViewModel, StickerTabTemplateDetailViewModel.Factory> { factory ->
            factory.create(key = key)
        }
        StickerTabTemplateDetailRoute(
            viewModel = viewModel,
            onCloseClick = onBackClick,
            onStickerClick = onStickerClick,
            onUseInTemplateClick = onUseInTemplateClick,
        )
    }
}

/** 스티커 화면의 ViewModel 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun StickerRoute(
    viewModel: StickerViewModel,
    onCategoryClick: (String) -> Unit,
    onStickerClick: (String, Int) -> Unit,
    onStickerUrlClick: (Long, String, String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackSideEffect(sideEffect = viewModel.sideEffect)
    StickerScreen(
        uiState = uiState,
        onRefresh = viewModel::onRefresh,
        onCategoryArrowClick = { category -> onCategoryClick(category.apiValue) },
        onStickerClick = { sticker ->
            val imageUrl = sticker.imageUrl
            if (!imageUrl.isNullOrBlank()) {
                onStickerUrlClick(sticker.stickerId, sticker.name, imageUrl)
            } else if (sticker.imageResId != 0) {
                onStickerClick(sticker.name, sticker.imageResId)
            }
        },
    )
}

/** 스티커 카테고리 상세 화면의 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun StickerCategoryDetailRoute(
    viewModel: StickerCategoryDetailViewModel,
    onBackClick: () -> Unit,
    onStickerClick: (String, Int) -> Unit,
    onStickerUrlClick: (Long, String, String) -> Unit,
    onStickerImagePicked: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val launchPhotoPicker = rememberPhotoPickerLauncher(onPicked = onStickerImagePicked)

    TrackCategoryDetailSideEffect(sideEffect = viewModel.sideEffect)
    StickerCategoryDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onSubCategoryClick = viewModel::onSubCategoryClick,
        onStickerClick = { sticker ->
            val imageUrl = sticker.imageUrl
            if (!imageUrl.isNullOrBlank()) {
                onStickerUrlClick(sticker.stickerId, sticker.name, imageUrl)
            } else if (sticker.imageResId != 0) {
                onStickerClick(sticker.name, sticker.imageResId)
            }
        },
        onCreateMyStickerClick = launchPhotoPicker,
    )
}

@Composable
private fun TrackCategoryDetailSideEffect(
    sideEffect: Flow<StickerCategoryDetailSideEffect>,
) {
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { }
    }
}

/** 스티커 템플릿 상세 목록 화면의 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun StickerTabListRoute(
    viewModel: StickerTabListViewModel,
    onBackClick: () -> Unit,
    onTemplateClick: (String) -> Unit,
    onStickerClick: (String, Int) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackTabListSideEffect(sideEffect = viewModel.sideEffect)
    StickerTabListScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onTemplateClick = onTemplateClick,
        onStickerClick = onStickerClick,
    )
}

/** 스티커 상세 오버레이 화면의 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun StickerTabStickerDetailRoute(
    viewModel: StickerTabStickerDetailViewModel,
    onCloseClick: () -> Unit,
    onUseInStickerClick: (String, Int) -> Unit,
    onUseInStickerUrlClick: (String, String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var pendingStickerResId by rememberSaveable { mutableIntStateOf(value = 0) }
    var pendingStickerUrl by rememberSaveable { mutableStateOf<String?>(value = null) }
    var copyToastTrigger by remember { mutableIntStateOf(value = 0) }
    var isCopyToastVisible by remember { mutableStateOf(value = false) }
    var saveSnackbarTrigger by remember { mutableIntStateOf(value = 0) }
    var saveSnackbarMessage by remember { mutableStateOf<String?>(value = null) }
    var saveSnackbarType by remember { mutableStateOf(value = ScoopToastType.Success) }
    val launchPhotoPicker = rememberPhotoPickerLauncher(
        onPicked = { imageUri ->
            val stickerUrl = pendingStickerUrl
            if (!stickerUrl.isNullOrBlank()) {
                onUseInStickerUrlClick(imageUri, stickerUrl)
                viewModel.onStickerUsed()
            } else if (pendingStickerResId != 0) {
                onUseInStickerClick(imageUri, pendingStickerResId)
                viewModel.onStickerUsed()
            }
        },
    )

    LaunchedEffect(key1 = copyToastTrigger) {
        if (copyToastTrigger > 0) {
            isCopyToastVisible = true
            delay(timeMillis = 2500L)
            isCopyToastVisible = false
        }
    }

    LaunchedEffect(key1 = saveSnackbarTrigger) {
        if (saveSnackbarTrigger > 0) {
            delay(timeMillis = 2500L)
            saveSnackbarMessage = null
        }
    }

    TrackTabStickerDetailSideEffect(
        sideEffect = viewModel.sideEffect,
        onShowSaveSnackbar = { message, isSaved ->
            saveSnackbarMessage = message
            saveSnackbarType = if (isSaved) ScoopToastType.Success else ScoopToastType.Cancel
            saveSnackbarTrigger++
        },
    )
    StickerTabStickerDetailScreen(
        uiState = uiState,
        onCloseClick = onCloseClick,
        onToggleSaveClick = viewModel::onToggleSaveClick,
        isCopyToastVisible = isCopyToastVisible,
        onCopyClick = {
            coroutineScope.launch {
                val imageUrl = uiState.imageUrl
                val copied = when {
                    !imageUrl.isNullOrBlank() -> copyStickerUrlToClipboard(
                        context = context,
                        imageUrl = imageUrl,
                        label = uiState.stickerName,
                    )

                    uiState.imageResId != 0 -> copyStickerToClipboard(
                        context = context,
                        imageResId = uiState.imageResId,
                        label = uiState.stickerName,
                    )

                    else -> false
                }
                if (copied) {
                    viewModel.onStickerUsed()
                    copyToastTrigger++
                }
            }
        },
        onOpenInstagramClick = { openInstagramApp(context = context) },
        onUseInStickerClick = { imageResId ->
            pendingStickerUrl = uiState.imageUrl
            pendingStickerResId = imageResId
            launchPhotoPicker()
        },
        saveSnackbarMessage = saveSnackbarMessage,
        saveSnackbarType = saveSnackbarType,
    )
}

/** 템플릿 상세 오버레이 화면의 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun StickerTabTemplateDetailRoute(
    viewModel: StickerTabTemplateDetailViewModel,
    onCloseClick: () -> Unit,
    onStickerClick: (String, Int) -> Unit,
    onUseInTemplateClick: (String, List<Int>) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingStickerResIds by remember { mutableStateOf<List<Int>>(value = emptyList()) }
    val launchPhotoPicker = rememberPhotoPickerLauncher(
        onPicked = { imageUri ->
            onUseInTemplateClick(imageUri, pendingStickerResIds)
        },
    )

    TrackTabTemplateDetailSideEffect(sideEffect = viewModel.sideEffect)
    StickerTabTemplateDetailScreen(
        uiState = uiState,
        onCloseClick = onCloseClick,
        onStickerClick = onStickerClick,
        onUseInTemplateClick = { imageResIds ->
            pendingStickerResIds = imageResIds
            launchPhotoPicker()
        },
    )
}

@Composable
private fun rememberPhotoPickerLauncher(
    onPicked: (String) -> Unit,
): () -> Unit {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onPicked(uri.toString())
            }
        },
    )
    return {
        photoPicker.launch(
            input = PickVisualMediaRequest(
                mediaType = ActivityResultContracts.PickVisualMedia.ImageOnly,
            ),
        )
    }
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

@Composable
private fun TrackTabStickerDetailSideEffect(
    sideEffect: Flow<StickerTabStickerDetailSideEffect>,
    onShowSaveSnackbar: (String, Boolean) -> Unit,
) {
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                is StickerTabStickerDetailSideEffect.ShowSaveSnackbar -> {
                    onShowSaveSnackbar(effect.message, effect.isSaved)
                }
            }
        }
    }
}

@Composable
private fun TrackTabTemplateDetailSideEffect(sideEffect: Flow<StickerTabTemplateDetailSideEffect>) {
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { }
    }
}
