package com.hachiware.scoop.feature.sticker.impl

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.template.usecase.GetTemplateCategoriesUseCase
import com.hachiware.scoop.feature.sticker.impl.contract.StickerEvent
import com.hachiware.scoop.feature.sticker.impl.contract.StickerReducer
import com.hachiware.scoop.feature.sticker.impl.contract.StickerSideEffect
import com.hachiware.scoop.feature.sticker.impl.contract.StickerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** 스티커 화면의 상태를 관리한다. */
@HiltViewModel
internal class StickerViewModel @Inject constructor(
    private val getTemplateCategoriesUseCase: GetTemplateCategoriesUseCase,
) : BaseViewModel<StickerUiState, StickerEvent, StickerSideEffect>(
    initialState = StickerUiState(),
    reducer = StickerReducer(),
) {
    init {
        loadCategories()
    }

    fun onCategoryFocused(index: Int) {
        sendEvent(event = StickerEvent.CategoryFocused(index = index))
    }

    private fun loadCategories() {
        viewModelScope.launch {
            val categories = getTemplateCategoriesUseCase()
            sendEvent(event = StickerEvent.CategoriesLoaded(categories = categories))
        }
    }
}
