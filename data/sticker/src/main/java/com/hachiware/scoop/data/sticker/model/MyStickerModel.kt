package com.hachiware.scoop.data.sticker.model

import com.hachiware.scoop.data.sticker.datasource.MyStickerEntity

data class MyStickerModel(
    val id: String,
    val imagePath: String,
    val width: Int,
    val height: Int,
    val savedAtMillis: Long,
)

internal fun MyStickerEntity.toMyStickerModel(): MyStickerModel = MyStickerModel(
    id = id,
    imagePath = imagePath,
    width = width,
    height = height,
    savedAtMillis = savedAtMillis,
)
