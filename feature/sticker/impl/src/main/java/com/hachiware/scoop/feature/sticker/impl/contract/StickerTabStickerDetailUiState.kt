package com.hachiware.scoop.feature.sticker.impl.contract

/** 스티커 상세 화면의 UI 상태. */
internal data class StickerTabStickerDetailUiState(
    val stickerName: String,
    val imageResId: Int = 0,
    val imageUrl: String? = null,
    val isSaved: Boolean = false,
)
