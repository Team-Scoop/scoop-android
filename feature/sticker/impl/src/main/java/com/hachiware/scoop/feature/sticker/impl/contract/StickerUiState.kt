package com.hachiware.scoop.feature.sticker.impl.contract

import com.hachiware.scoop.domain.template.model.TemplateCategory

/** 스티커 화면의 UI 상태. */
internal data class StickerUiState(
    val categories: List<TemplateCategory> = emptyList(),
    val selectedCategoryIndex: Int = 3, // 초기 강조 항목: 미니멀
)
