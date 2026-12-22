package com.hachiware.scoop.feature.intake.impl

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.intake.api.IntakeKey
import com.hachiware.scoop.feature.intake.impl.contract.Cutout
import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import com.hachiware.scoop.feature.intake.impl.contract.IntakeEvent
import com.hachiware.scoop.feature.intake.impl.contract.IntakeSideEffect
import kotlinx.coroutines.flow.Flow

/** 본 앱과 데모 앱이 같은 목적지와 Route를 등록한다. */
fun EntryProviderScope<NavKey>.registerIntakeScreen(
    onBackClick: () -> Unit,
    onStickerSaved: () -> Unit,
) {
    entry<IntakeKey> { key ->
        val viewModel = hiltViewModel<IntakeViewModel, IntakeViewModel.Factory> { factory ->
            factory.create(key = key)
        }
        IntakeRoute(
            viewModel = viewModel,
            onBackClick = onBackClick,
            onStickerSaved = onStickerSaved,
        )
    }
}

/** 목적지의 ViewModel에서 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun IntakeRoute(
    viewModel: IntakeViewModel,
    onBackClick: () -> Unit,
    onStickerSaved: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let { viewModel.sendEvent(event = IntakeEvent.ImagePicked(imageUri = it.toString())) }
        },
    )

    TrackSideEffect(
        sideEffect = viewModel.sideEffect,
        navigateToBack = onBackClick,
        finishWithSavedSticker = onStickerSaved,
        saveSticker = viewModel::saveSticker,
        loadImage = viewModel::loadImage,
        extractObject = viewModel::extractObject,
    )
    IntakeScreen(
        uiState = uiState,
        sendEvent = viewModel::sendEvent,
        onPickImageClick = {
            photoPicker.launch(
                input = PickVisualMediaRequest(
                    mediaType = ActivityResultContracts.PickVisualMedia.ImageOnly,
                ),
            )
        },
    )
}

@Composable
private fun TrackSideEffect(
    sideEffect: Flow<IntakeSideEffect>,
    navigateToBack: () -> Unit,
    finishWithSavedSticker: () -> Unit,
    saveSticker: (cutout: Cutout) -> Unit,
    loadImage: (imageUri: String) -> Unit,
    extractObject: (image: Bitmap, lasso: List<ImagePoint>) -> Unit,
) {
    val currentNavigateToBack by rememberUpdatedState(newValue = navigateToBack)

    val currentFinishWithSavedSticker by rememberUpdatedState(newValue = finishWithSavedSticker)

    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                IntakeSideEffect.NavigateToBack -> currentNavigateToBack()
                IntakeSideEffect.FinishWithSavedSticker -> currentFinishWithSavedSticker()
                is IntakeSideEffect.SaveSticker -> saveSticker(effect.cutout)
                is IntakeSideEffect.LoadImage -> loadImage(effect.imageUri)
                is IntakeSideEffect.ExtractObject -> extractObject(effect.image, effect.lasso)
            }
        }
    }
}
