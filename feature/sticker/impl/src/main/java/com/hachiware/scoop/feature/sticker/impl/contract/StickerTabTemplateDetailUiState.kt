package com.hachiware.scoop.feature.sticker.impl.contract

import com.hachiware.scoop.domain.template.model.TemplateSticker

/** 템플릿 상세 화면의 UI 상태. */
internal data class StickerTabTemplateDetailUiState(
    val templateName: String,
    val stickers: List<TemplateSticker> = emptyList(),
)
