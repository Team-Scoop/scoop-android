package com.hachiware.scoop.data.sticker.model

import com.hachiware.scoop.data.sticker.remote.StickerResponse

/** 서버에서 조회한 카탈로그 스티커 모델이다. */
data class StickerItemModel(
    val id: Long,
    val name: String,
    val firstStickerMood: String,
    val secondStickerMood: String,
    val stickerUrl: String,
)

internal fun StickerResponse.toStickerItemModel(): StickerItemModel = StickerItemModel(
    id = id,
    name = name,
    firstStickerMood = firstStickerMood,
    secondStickerMood = secondStickerMood,
    stickerUrl = stickerUrl,
)
