package com.hachiware.scoop.domain.sticker.model

import com.hachiware.scoop.data.sticker.model.StickerItemModel

/** 서버에서 조회한 카탈로그 스티커 도메인 모델이다. */
data class StickerItem(
    val id: Long,
    val name: String,
    val firstStickerMood: StickerCategory?,
    val rawFirstStickerMood: String,
    val secondStickerMood: StickerSubCategory?,
    val rawSecondStickerMood: String,
    val stickerUrl: String,
)

internal fun StickerItemModel.toStickerItem(): StickerItem = StickerItem(
    id = id,
    name = name,
    firstStickerMood = StickerCategory.fromApiValue(apiValue = firstStickerMood),
    rawFirstStickerMood = firstStickerMood,
    secondStickerMood = StickerSubCategory.fromApiValue(apiValue = secondStickerMood),
    rawSecondStickerMood = secondStickerMood,
    stickerUrl = stickerUrl,
)
