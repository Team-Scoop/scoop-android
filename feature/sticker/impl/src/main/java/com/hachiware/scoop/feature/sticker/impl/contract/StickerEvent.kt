package com.hachiware.scoop.feature.sticker.impl.contract

/** 스티커 화면에서 발생하는 사용자·시스템 이벤트. */
internal sealed interface StickerEvent {
    data class CategoryFocused(val index: Int) : StickerEvent
}
