package com.hachiware.scoop.feature.sticker.impl

import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.feature.sticker.impl.contract.StickerEvent
import com.hachiware.scoop.feature.sticker.impl.contract.StickerReducer
import com.hachiware.scoop.feature.sticker.impl.contract.StickerSideEffect
import com.hachiware.scoop.feature.sticker.impl.contract.StickerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** 스티커 화면의 상태를 관리한다. */
@HiltViewModel
internal class StickerViewModel @Inject constructor() : BaseViewModel<StickerUiState, StickerEvent, StickerSideEffect>(
    initialState = StickerUiState(),
    reducer = StickerReducer(),
) {

    fun onCategoryFocused(index: Int) {
        sendEvent(event = StickerEvent.CategoryFocused(index = index))
    }
}
