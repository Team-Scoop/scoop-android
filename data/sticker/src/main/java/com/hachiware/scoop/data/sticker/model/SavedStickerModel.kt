package com.hachiware.scoop.data.sticker.model

/** 사용자가 보관한 서버 스티커. 필드는 API 설계서의 스티커 응답(`id`, `name`, `stickerMood`, `stickerUrl`)을 따른다. */
data class SavedStickerModel(
    val id: Long,
    val name: String,
    val mood: String,
    val imageUrl: String,
)
