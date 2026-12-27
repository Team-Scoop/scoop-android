package com.hachiware.scoop.feature.sticker.impl

import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.feature.sticker.api.StickerTabStickerDetailKey
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabStickerDetailEvent
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabStickerDetailReducer
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabStickerDetailSideEffect
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabStickerDetailUiState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel

/** 스티커 상세 화면의 상태를 관리한다. */
@HiltViewModel(assistedFactory = StickerTabStickerDetailViewModel.Factory::class)
internal class StickerTabStickerDetailViewModel @AssistedInject constructor(
    @Assisted key: StickerTabStickerDetailKey,
) : BaseViewModel<StickerTabStickerDetailUiState, StickerTabStickerDetailEvent, StickerTabStickerDetailSideEffect>(
    initialState = StickerTabStickerDetailUiState(
        stickerName = key.name,
        imageResId = key.imageResId,
        imageUrl = key.imageUrl,
    ),
    reducer = StickerTabStickerDetailReducer(),
) {
    @AssistedFactory
    interface Factory {
        fun create(key: StickerTabStickerDetailKey): StickerTabStickerDetailViewModel
    }

    fun onToggleSaveClick() {
        sendEvent(event = StickerTabStickerDetailEvent.ToggleSave)
    }
}
