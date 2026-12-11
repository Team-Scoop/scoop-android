package com.hachiware.scoop.feature.sticker.impl.contract

import com.hachiware.scoop.domain.template.model.TemplateCategory

/** 스티커 템플릿 상세 목록 화면의 이벤트. */
internal sealed interface StickerTabListEvent {
    data class TemplatesLoaded(val templates: List<TemplateCategory>) : StickerTabListEvent
    data class TemplateSelected(val keyword: String) : StickerTabListEvent
}
