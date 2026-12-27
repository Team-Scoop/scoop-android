package com.hachiware.scoop.data.sticker.model

import com.hachiware.scoop.data.sticker.remote.StickerResponse

/** 사용자가 보관한 서버 스티커. */
data class SavedStickerModel(
    val id: Long,
    val name: String,
    val firstMood: String,
    val secondMood: String,
    val imageUrl: String,
)

internal fun StickerResponse.toSavedStickerModel(): SavedStickerModel = SavedStickerModel(
    id = id,
    name = name,
    firstMood = firstStickerMood,
    secondMood = secondStickerMood,
    imageUrl = stickerUrl,
)
