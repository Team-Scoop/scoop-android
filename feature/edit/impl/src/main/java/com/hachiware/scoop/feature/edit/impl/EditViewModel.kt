package com.hachiware.scoop.feature.edit.impl

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.domain.edit.usecase.CreateShareImageUseCase
import com.hachiware.scoop.domain.edit.usecase.GetEditUseCase
import com.hachiware.scoop.domain.edit.usecase.SaveEditImageUseCase
import com.hachiware.scoop.feature.edit.api.EditKey
import com.hachiware.scoop.feature.edit.impl.contract.EditEvent
import com.hachiware.scoop.feature.edit.impl.contract.EditReducer
import com.hachiware.scoop.feature.edit.impl.contract.EditSideEffect
import com.hachiware.scoop.feature.edit.impl.contract.EditUiState
import com.hachiware.scoop.feature.edit.impl.contract.StickerCategory
import com.hachiware.scoop.feature.edit.impl.export.EditImageRenderer
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/** 진입 키의 사진으로 시작해 첫 구독 시 조회를 한 번 요청하고, 조회·저장·공유 준비의 결과를 이벤트로 되돌려 보낸다. */
@HiltViewModel(assistedFactory = EditViewModel.Factory::class)
internal class EditViewModel @AssistedInject constructor(
    @Assisted key: EditKey,
    private val getEditUseCase: GetEditUseCase,
    private val saveEditImageUseCase: SaveEditImageUseCase,
    private val createShareImageUseCase: CreateShareImageUseCase,
    private val imageRenderer: EditImageRenderer,
) : BaseViewModel<EditUiState, EditEvent, EditSideEffect>(
    initialState = EditUiState(imageUri = key.imageUri),
    reducer = EditReducer(),
) {
    private var hasRequestedEdit = false

    @AssistedFactory
    interface Factory {
        fun create(key: EditKey): EditViewModel
    }

    // 구독을 다시 시작할 때마다 호출되므로, 재조회가 입력한 제목을 덮어쓰지 않도록 한 번만 요청한다.
    override fun initialize() {
        if (hasRequestedEdit) return

        hasRequestedEdit = true
        sendEvent(event = EditEvent.RequestEdit)
    }

    fun loadEdit() {
        viewModelScope.launch {
            val edit = getEditUseCase()
            sendEvent(event = EditEvent.EditLoaded(title = edit.title))
        }
    }

    /** 사진에서 배경색을 뽑는다. 실패하면 기본 배경을 그대로 둔다. */
    fun loadBackgroundGradient(imageUri: String) {
        viewModelScope.launch {
            try {
                val gradient = imageRenderer.loadGradient(imageUri = imageUri)
                sendEvent(event = EditEvent.BackgroundGradientLoaded(gradient = gradient))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w("EditViewModel", "배경색을 뽑지 못했다.", exception)
            }
        }
    }

    /** 사진을 합성해 저장한다. 어느 단계에서 실패하든 저장 실패로 알린다. */
    fun saveImage(imageUri: String, stickers: List<PlacedSticker>) {
        viewModelScope.launch {
            try {
                val image = imageRenderer.render(imageUri = imageUri, stickers = stickers)
                val savedUri = saveEditImageUseCase(image = image)
                sendEvent(event = EditEvent.SaveSucceeded(imageUri = savedUri))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("EditViewModel", "사진 저장에 실패했다.", exception)
                sendEvent(event = EditEvent.SaveFailed)
            }
        }
    }

    /** 사진을 합성해 공유용 파일을 만든다. 어느 단계에서 실패하든 공유 실패로 알린다. */
    fun createStoryImage(imageUri: String, stickers: List<PlacedSticker>) {
        viewModelScope.launch {
            try {
                val image = imageRenderer.renderStory(imageUri = imageUri, stickers = stickers)
                val shareUri = createShareImageUseCase(image = image)
                sendEvent(event = EditEvent.ShareImageReady(imageUri = shareUri))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("EditViewModel", "공유할 이미지를 만들지 못했다.", exception)
                sendEvent(event = EditEvent.ShareFailed)
            }
        }
    }

    fun onInstagramShareClick(isInstagramInstalled: Boolean) {
        sendEvent(event = EditEvent.InstagramShareClicked(isInstagramInstalled = isInstagramInstalled))
    }

    fun onShareFail() {
        sendEvent(event = EditEvent.ShareFailed)
    }

    fun onInstagramPopupDismiss() {
        sendEvent(event = EditEvent.InstagramPopupDismissed)
    }

    fun onPlayStoreClick() {
        sendEvent(event = EditEvent.PlayStoreClicked)
    }

    fun onSavePhotoClick() {
        sendEvent(event = EditEvent.SaveClicked)
    }

    fun onSaveResultDismiss() {
        sendEvent(event = EditEvent.SaveResultDismissed)
    }

    fun onOpenSavedImageClick() {
        sendEvent(event = EditEvent.OpenSavedImageClicked)
    }

    fun onNextClick() {
        sendEvent(event = EditEvent.NextClicked)
    }

    fun onBackClick() {
        sendEvent(event = EditEvent.BackClicked)
    }

    fun onExitPopupDismiss() {
        sendEvent(event = EditEvent.ExitPopupDismissed)
    }

    fun onExitConfirm() {
        sendEvent(event = EditEvent.ExitConfirmed)
    }

    fun onStickerToolClick() {
        sendEvent(event = EditEvent.StickerToolClicked)
    }

    fun onStickerCategoryClick(category: StickerCategory) {
        sendEvent(event = EditEvent.StickerCategoryClicked(category = category))
    }

    fun onStickerAdd(stickerKey: String) {
        sendEvent(event = EditEvent.StickerAdded(stickerKey = stickerKey))
    }

    fun onStickerGestureStart(id: Long) {
        sendEvent(event = EditEvent.StickerGestureStarted(id = id))
    }

    fun onStickerTransformCommit(id: Long, transform: StickerTransform) {
        sendEvent(event = EditEvent.StickerTransformCommitted(id = id, transform = transform))
    }

    fun onStickerDuplicateClick(id: Long) {
        sendEvent(event = EditEvent.StickerDuplicateClicked(id = id))
    }

    fun onStickerDelete(id: Long) {
        sendEvent(event = EditEvent.StickerDeleted(id = id))
    }

    fun onCanvasTap() {
        sendEvent(event = EditEvent.CanvasTapped)
    }

    fun onUndoClick() {
        sendEvent(event = EditEvent.UndoClicked)
    }

    fun onRedoClick() {
        sendEvent(event = EditEvent.RedoClicked)
    }

    fun onTitleChanged(title: String) {
        sendEvent(event = EditEvent.TitleChanged(title = title))
    }
}
