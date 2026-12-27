package com.hachiware.scoop.feature.sticker.impl.contract

import androidx.compose.runtime.Immutable
import com.hachiware.scoop.domain.sticker.model.StickerCategory
import com.hachiware.scoop.domain.sticker.model.StickerSubCategory

/** 스티커 카테고리 상세 화면(depth 2 탭 + 3열 그리드)의 UI 상태. */
@Immutable
internal data class StickerCategoryDetailUiState(
    val category: StickerCategory,
    val subCategories: List<StickerSubCategory> = category.subCategories,
    val selectedSubCategory: StickerSubCategory? = category.subCategories.firstOrNull(),
    val allCategoryStickers: List<StickerPreviewUiItem> = emptyList(),
    val stickers: List<StickerPreviewUiItem> = emptyList(),
    val isLoaded: Boolean = false,
)
