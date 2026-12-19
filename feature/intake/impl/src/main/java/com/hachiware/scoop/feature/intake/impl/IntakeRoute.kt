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
import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import com.hachiware.scoop.feature.intake.impl.contract.IntakeEvent
import com.hachiware.scoop.feature.intake.impl.contract.IntakeSideEffect
import kotlinx.coroutines.flow.Flow

/** 본 앱과 데모 앱이 같은 목적지와 Route를 등록한다. */
fun EntryProviderScope<NavKey>.registerIntakeScreen(onBackClick: () -> Unit) {
    entry<IntakeKey> {
        val viewModel = hiltViewModel<IntakeViewModel>()
        IntakeRoute(viewModel = viewModel, onBackClick = onBackClick)
    }
}

/** 목적지의 ViewModel에서 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun IntakeRoute(
    viewModel: IntakeViewModel,
    onBackClick: () -> Unit,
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
    loadImage: (imageUri: String) -> Unit,
    extractObject: (image: Bitmap, lasso: List<ImagePoint>) -> Unit,
) {
    val currentNavigateToBack by rememberUpdatedState(newValue = navigateToBack)

    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                IntakeSideEffect.NavigateToBack -> currentNavigateToBack()
                is IntakeSideEffect.LoadImage -> loadImage(effect.imageUri)
                is IntakeSideEffect.ExtractObject -> extractObject(effect.image, effect.lasso)
            }
        }
    }
}
