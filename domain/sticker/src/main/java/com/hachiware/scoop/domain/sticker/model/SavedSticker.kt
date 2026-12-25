package com.hachiware.scoop.domain.sticker.model

import com.hachiware.scoop.data.sticker.model.SavedStickerModel

/** 사용자가 [savedAtMillis]에 보관한 서버 스티커. */
data class SavedSticker(
    val id: Long,
    val name: String,
    val mood: String,
    val imageUrl: String,
    val savedAtMillis: Long,
)

internal fun SavedStickerModel.toSavedSticker(): SavedSticker = SavedSticker(
    id = id,
    name = name,
    mood = mood,
    imageUrl = imageUrl,
    savedAtMillis = savedAtMillis,
)
