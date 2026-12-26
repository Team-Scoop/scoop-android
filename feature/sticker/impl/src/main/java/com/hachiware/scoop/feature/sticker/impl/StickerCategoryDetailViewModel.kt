package com.hachiware.scoop.feature.sticker.impl

import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.sticker.model.StickerCategory
import com.hachiware.scoop.domain.sticker.model.StickerSubCategory
import com.hachiware.scoop.feature.sticker.api.StickerCategoryDetailKey
import com.hachiware.scoop.feature.sticker.impl.contract.DefaultStickerCategorySections
import com.hachiware.scoop.feature.sticker.impl.contract.StickerCategoryDetailEvent
import com.hachiware.scoop.feature.sticker.impl.contract.StickerCategoryDetailReducer
import com.hachiware.scoop.feature.sticker.impl.contract.StickerCategoryDetailSideEffect
import com.hachiware.scoop.feature.sticker.impl.contract.StickerCategoryDetailUiState
import com.hachiware.scoop.feature.sticker.impl.contract.StickerPreviewUiItem
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel

/** 스티커 카테고리 상세 화면의 상태를 관리한다. */
@HiltViewModel(assistedFactory = StickerCategoryDetailViewModel.Factory::class)
internal class StickerCategoryDetailViewModel @AssistedInject constructor(
    @Assisted private val key: StickerCategoryDetailKey,
) : BaseViewModel<StickerCategoryDetailUiState, StickerCategoryDetailEvent, StickerCategoryDetailSideEffect>(
    initialState = createInitialState(categoryApiValue = key.categoryApiValue),
    reducer = StickerCategoryDetailReducer(),
) {
    @AssistedFactory
    interface Factory {
        fun create(key: StickerCategoryDetailKey): StickerCategoryDetailViewModel
    }

    fun onSubCategoryClick(subCategory: StickerSubCategory) {
        if (uiState.value.selectedSubCategory == subCategory) return
        val category = uiState.value.category
        sendEvent(
            event = StickerCategoryDetailEvent.SubCategorySelected(
                subCategory = subCategory,
                stickers = stickersFor(category = category, subCategory = subCategory),
            ),
        )
    }

    private companion object {
        const val AllDummyStickerCount = 18
        const val SubCategoryDummyStickerCount = 9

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
                stickers = stickersFor(category = category, subCategory = initialSubCategory),
            )
        }

        /**
         * 서버 스티커 목록 API 연동 전까지 로컬 더미 스티커를 하위 카테고리별로 구성한다.
         * - `ALL` 또는 하위 카테고리 없음: 해당 depth 1 기본 스티커를 3열 그리드 스크롤 확인이 가능하도록 확장 표출
         * - 특정 depth 2 선택: 해당 하위 카테고리 인덱스로 회전한 목록 표출
         */
        fun stickersFor(
            category: StickerCategory,
            subCategory: StickerSubCategory?,
        ): List<StickerPreviewUiItem> {
            val baseStickers = DefaultStickerCategorySections
                .firstOrNull { section -> section.category == category }
                ?.stickers
                .orEmpty()
            if (baseStickers.isEmpty()) return emptyList()

            val subKey = subCategory?.apiValue ?: "ALL"
            val offset = if (subCategory == null || subCategory == StickerSubCategory.ALL) {
                0
            } else {
                category.subCategories.indexOf(element = subCategory).coerceAtLeast(minimumValue = 0)
            }
            val targetCount = if (subCategory == null || subCategory == StickerSubCategory.ALL) {
                AllDummyStickerCount
            } else {
                SubCategoryDummyStickerCount
            }

            return List(size = targetCount) { index ->
                val source = baseStickers[(index + offset) % baseStickers.size]
                source.copy(id = "${category.apiValue}_${subKey}_$index")
            }
        }
    }
}
