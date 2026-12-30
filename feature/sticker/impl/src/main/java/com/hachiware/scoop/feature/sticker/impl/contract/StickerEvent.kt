package com.hachiware.scoop.feature.sticker.impl.contract

import com.hachiware.scoop.domain.sticker.model.StickerItem
import com.hachiware.scoop.domain.template.model.TemplateCategory

/** 스티커 화면에서 발생하는 사용자·시스템 이벤트. */
internal sealed interface StickerEvent {
    data class StickersLoaded(val stickers: List<StickerItem>) : StickerEvent
    data object RefreshStarted : StickerEvent
    data object RefreshFinished : StickerEvent
    data class CategoriesLoaded(val categories: List<TemplateCategory>) : StickerEvent
    data class CategoryFocused(val index: Int) : StickerEvent
}
