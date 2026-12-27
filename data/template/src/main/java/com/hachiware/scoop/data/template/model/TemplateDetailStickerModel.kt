package com.hachiware.scoop.data.template.model

import com.hachiware.scoop.data.template.remote.TemplateDetailStickerResponse

/** 서버에서 조회한 템플릿 상세 포함 스티커 모델이다. */
data class TemplateDetailStickerModel(
    val id: Long,
    val name: String,
    val firstStickerMood: String,
    val secondStickerMood: String,
    val stickerUrl: String,
)

internal fun TemplateDetailStickerResponse.toTemplateDetailStickerModel(): TemplateDetailStickerModel =
    TemplateDetailStickerModel(
        id = id,
        name = name,
        firstStickerMood = firstStickerMood,
        secondStickerMood = secondStickerMood,
        stickerUrl = stickerUrl,
    )
