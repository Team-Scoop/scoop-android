package com.hachiware.scoop.feature.sticker.impl.contract

/** 스티커 상세 화면의 단발성 부수 효과. */
internal sealed interface StickerTabStickerDetailSideEffect {
    data class ShowSaveSnackbar(
        val message: String,
        val isSaved: Boolean,
    ) : StickerTabStickerDetailSideEffect
}
