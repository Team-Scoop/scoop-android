package com.hachiware.scoop.feature.sticker.impl.contract

import com.hachiware.scoop.domain.template.model.TemplateCategory
import com.hachiware.scoop.domain.template.model.TemplateSticker

/** 스티커 템플릿 상세 목록 화면의 UI 상태. */
internal data class StickerTabListUiState(
    val selectedKeyword: String,
    val categories: List<TemplateCategory> = emptyList(),
) {
    val selectedCategoryIndex: Int
        get() = categories.indexOfFirst { category -> category.keyword == selectedKeyword }
            .coerceAtLeast(minimumValue = 0)

    val selectedCategoryStickers: List<TemplateSticker>
        get() = categories.getOrNull(index = selectedCategoryIndex)?.stickers.orEmpty()
}
