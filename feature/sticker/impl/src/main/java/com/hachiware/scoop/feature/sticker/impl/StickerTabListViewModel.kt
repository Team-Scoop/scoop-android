package com.hachiware.scoop.feature.sticker.impl

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.template.usecase.GetTemplateCategoriesUseCase
import com.hachiware.scoop.feature.sticker.api.StickerTabListKey
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabListEvent
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabListReducer
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabListSideEffect
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabListUiState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch

/** 스티커 템플릿 상세 목록 화면의 상태를 관리한다. */
@HiltViewModel(assistedFactory = StickerTabListViewModel.Factory::class)
internal class StickerTabListViewModel @AssistedInject constructor(
    @Assisted key: StickerTabListKey,
    private val getTemplateCategoriesUseCase: GetTemplateCategoriesUseCase,
) : BaseViewModel<StickerTabListUiState, StickerTabListEvent, StickerTabListSideEffect>(
    initialState = StickerTabListUiState(selectedKeyword = key.keyword),
    reducer = StickerTabListReducer(),
) {
    @AssistedFactory
    interface Factory {
        fun create(key: StickerTabListKey): StickerTabListViewModel
    }

    init {
        loadTemplates()
    }

    fun onCategorySelected(keyword: String) {
        sendEvent(event = StickerTabListEvent.TemplateSelected(keyword = keyword))
    }

    private fun loadTemplates() {
        viewModelScope.launch {
            val templates = getTemplateCategoriesUseCase()
            sendEvent(event = StickerTabListEvent.TemplatesLoaded(templates = templates))
        }
    }
}
