package com.hachiware.scoop.feature.home.impl.contract

import com.hachiware.scoop.domain.template.model.TemplateSticker

/** 홈 탭 템플릿 상세 화면의 UI 상태. */
internal data class HomeTabTemplateDetailUiState(
    val templateName: String = "템플릿 이름",
    val previewImageUrl: String? = null,
    val previewImageResId: Int = 0,
    val stickers: List<TemplateSticker> = emptyList(),
    val selectedStickerIndex: Int? = null,
) {
    val selectedSticker: TemplateSticker?
        get() = selectedStickerIndex?.let { index -> stickers.getOrNull(index = index) }

    val isStickerSelected: Boolean
        get() = selectedSticker != null
}
