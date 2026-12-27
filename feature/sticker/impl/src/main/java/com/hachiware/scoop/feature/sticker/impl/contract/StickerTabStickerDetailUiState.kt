package com.hachiware.scoop.feature.sticker.impl.contract

import androidx.compose.runtime.Immutable

/** 스티커 상세 화면의 UI 상태. */
@Immutable
internal data class StickerTabStickerDetailUiState(
    val stickerId: Long = 0L,
    val stickerName: String,
    val imageResId: Int = 0,
    val imageUrl: String? = null,
    val isSaved: Boolean = false,
    val isSaveUpdating: Boolean = false,
)
