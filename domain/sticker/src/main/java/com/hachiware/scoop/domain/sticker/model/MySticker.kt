package com.hachiware.scoop.domain.sticker.model

import com.hachiware.scoop.data.sticker.model.MyStickerModel

/** 사용자가 사진에서 잘라 저장한 스티커. 이미지는 [imagePath]의 파일이다. */
data class MySticker(
    val id: String,
    val imagePath: String,
    val width: Int,
    val height: Int,
)

internal fun MyStickerModel.toMySticker(): MySticker = MySticker(
    id = id,
    imagePath = imagePath,
    width = width,
    height = height,
)
