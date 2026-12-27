package com.hachiware.scoop.feature.sticker.impl.contract

/** 스티커 상세 화면에서 발생하는 사용자 및 데이터 이벤트. */
internal sealed interface StickerTabStickerDetailEvent {
    data class SaveStateLoaded(val isSaved: Boolean) : StickerTabStickerDetailEvent
    data object SaveUpdateStarted : StickerTabStickerDetailEvent
    data class SaveUpdateSucceeded(val isSaved: Boolean) : StickerTabStickerDetailEvent
    data object SaveUpdateFailed : StickerTabStickerDetailEvent
}
