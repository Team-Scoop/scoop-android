package com.hachiware.scoop.feature.sticker.impl.contract

/** 스티커 상세 화면의 UI 상태. */
internal data class StickerTabStickerDetailUiState(
    val stickerName: String,
    val imageResId: Int,
    val isSaved: Boolean = false,
)
