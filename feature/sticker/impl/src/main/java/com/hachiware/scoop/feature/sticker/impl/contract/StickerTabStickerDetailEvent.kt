package com.hachiware.scoop.feature.sticker.impl.contract

/** 스티커 상세 화면에서 발생하는 사용자 이벤트. */
internal sealed interface StickerTabStickerDetailEvent {
    data object ToggleSave : StickerTabStickerDetailEvent
}
