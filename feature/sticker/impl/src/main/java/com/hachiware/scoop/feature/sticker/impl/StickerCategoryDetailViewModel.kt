package com.hachiware.scoop.feature.sticker.impl

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.sticker.model.StickerCategory
import com.hachiware.scoop.domain.sticker.model.StickerSubCategory
import com.hachiware.scoop.domain.sticker.usecase.GetStickersUseCase
import com.hachiware.scoop.feature.sticker.api.StickerCategoryDetailKey
import com.hachiware.scoop.feature.sticker.impl.contract.StickerCategoryDetailEvent
import com.hachiware.scoop.feature.sticker.impl.contract.StickerCategoryDetailReducer
import com.hachiware.scoop.feature.sticker.impl.contract.StickerCategoryDetailSideEffect
import com.hachiware.scoop.feature.sticker.impl.contract.StickerCategoryDetailUiState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** 스티커 카테고리 상세 화면의 상태를 관리한다. */
@HiltViewModel(assistedFactory = StickerCategoryDetailViewModel.Factory::class)
internal class StickerCategoryDetailViewModel @AssistedInject constructor(
    @Assisted private val key: StickerCategoryDetailKey,
    private val getStickersUseCase: GetStickersUseCase,
) : BaseViewModel<StickerCategoryDetailUiState, StickerCategoryDetailEvent, StickerCategoryDetailSideEffect>(
    initialState = createInitialState(categoryApiValue = key.categoryApiValue),
    reducer = StickerCategoryDetailReducer(),
) {
    @AssistedFactory
    interface Factory {
        fun create(key: StickerCategoryDetailKey): StickerCategoryDetailViewModel
    }

    init {
        loadStickers()
    }

    fun onSubCategoryClick(subCategory: StickerSubCategory) {
        if (uiState.value.selectedSubCategory == subCategory) return
        sendEvent(
            event = StickerCategoryDetailEvent.SubCategorySelected(
                subCategory = subCategory,
            ),
        )
    }

    private fun loadStickers() {
        viewModelScope.launch {
            try {
                val stickers = getStickersUseCase()
                sendEvent(event = StickerCategoryDetailEvent.StickersLoaded(stickers = stickers))
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (_: Throwable) {
                sendEvent(event = StickerCategoryDetailEvent.StickersLoadFailed)
            }
        }
    }

    private companion object {
        fun createInitialState(categoryApiValue: String): StickerCategoryDetailUiState {
            val category = StickerCategory.fromApiValue(apiValue = categoryApiValue)
                ?: StickerCategory.TRENDING
            val initialSubCategory = category.subCategories.firstOrNull { sub ->
                sub == StickerSubCategory.ALL
            } ?: category.subCategories.firstOrNull()

            return StickerCategoryDetailUiState(
                category = category,
                subCategories = category.subCategories,
                selectedSubCategory = initialSubCategory,
            )
        }
    }
}
