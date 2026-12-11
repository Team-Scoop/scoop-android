package com.hachiware.scoop.feature.sticker.impl.contract

import com.hachiware.scoop.domain.template.model.TemplateSticker

/** 템플릿 상세 화면에서 발생하는 사용자 및 데이터 이벤트. */
internal sealed interface StickerTabTemplateDetailEvent {
    data class StickersLoaded(val stickers: List<TemplateSticker>) : StickerTabTemplateDetailEvent
}
