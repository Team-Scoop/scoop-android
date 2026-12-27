package com.hachiware.scoop.domain.sticker.model

import com.hachiware.scoop.data.sticker.model.SavedStickerModel

/** 사용자가 보관한 서버 스티커. */
data class SavedSticker(
    val id: Long,
    val name: String,
    val firstMood: String,
    val secondMood: String,
    val imageUrl: String,
)

internal fun SavedStickerModel.toSavedSticker(): SavedSticker = SavedSticker(
    id = id,
    name = name,
    firstMood = firstMood,
    secondMood = secondMood,
    imageUrl = imageUrl,
)
