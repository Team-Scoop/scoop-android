package com.hachiware.scoop.feature.sticker.impl

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.sticker.usecase.GetStickersUseCase
import com.hachiware.scoop.domain.template.usecase.GetTemplateCategoriesUseCase
import com.hachiware.scoop.feature.sticker.impl.contract.StickerEvent
import com.hachiware.scoop.feature.sticker.impl.contract.StickerReducer
import com.hachiware.scoop.feature.sticker.impl.contract.StickerSideEffect
import com.hachiware.scoop.feature.sticker.impl.contract.StickerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

/** 스티커 화면의 상태를 관리한다. */
@HiltViewModel
internal class StickerViewModel @Inject constructor(
    private val getStickersUseCase: GetStickersUseCase,
    private val getTemplateCategoriesUseCase: GetTemplateCategoriesUseCase,
) : BaseViewModel<StickerUiState, StickerEvent, StickerSideEffect>(
    initialState = StickerUiState(),
    reducer = StickerReducer(),
) {
    init {
        loadStickers()
        loadCategories()
    }

    fun onCategoryFocused(index: Int) {
        sendEvent(event = StickerEvent.CategoryFocused(index = index))
    }

    private fun loadStickers() {
        viewModelScope.launch {
            try {
                val stickers = getStickersUseCase()
                sendEvent(event = StickerEvent.StickersLoaded(stickers = stickers))
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (_: Throwable) {
                // 네트워크 오류 시 앱이 중단되지 않도록 빈 상태를 유지한다.
            }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            val categories = getTemplateCategoriesUseCase()
            sendEvent(event = StickerEvent.CategoriesLoaded(categories = categories))
        }
    }
}
