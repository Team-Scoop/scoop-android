package com.hachiware.scoop.feature.sticker.impl

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.template.usecase.GetTemplateImagesUseCase
import com.hachiware.scoop.feature.sticker.api.StickerTabTemplateDetailKey
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabTemplateDetailEvent
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabTemplateDetailReducer
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabTemplateDetailSideEffect
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabTemplateDetailUiState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch

/** 템플릿 상세 화면의 상태를 관리한다. */
@HiltViewModel(assistedFactory = StickerTabTemplateDetailViewModel.Factory::class)
internal class StickerTabTemplateDetailViewModel @AssistedInject constructor(
    @Assisted private val key: StickerTabTemplateDetailKey,
    private val getTemplateImagesUseCase: GetTemplateImagesUseCase,
) : BaseViewModel<StickerTabTemplateDetailUiState, StickerTabTemplateDetailEvent, StickerTabTemplateDetailSideEffect>(
    initialState = StickerTabTemplateDetailUiState(templateName = key.keyword),
    reducer = StickerTabTemplateDetailReducer(),
) {
    @AssistedFactory
    interface Factory {
        fun create(key: StickerTabTemplateDetailKey): StickerTabTemplateDetailViewModel
    }

    init {
        loadTemplateStickers()
    }

    private fun loadTemplateStickers() {
        viewModelScope.launch {
            val stickers = getTemplateImagesUseCase(keyword = key.keyword)
            sendEvent(event = StickerTabTemplateDetailEvent.StickersLoaded(stickers = stickers))
        }
    }
}
