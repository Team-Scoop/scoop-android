package com.hachiware.scoop.domain.template.model

import com.hachiware.scoop.data.template.model.TemplateDetailStickerModel

/** 템플릿 상세 화면에서 표출하는 서버 스티커 도메인 모델이다. */
data class TemplateDetailSticker(
    val id: Long,
    val name: String,
    val firstStickerMood: String,
    val secondStickerMood: String,
    val stickerUrl: String,
)

internal fun TemplateDetailStickerModel.toTemplateDetailSticker(): TemplateDetailSticker =
    TemplateDetailSticker(
        id = id,
        name = name,
        firstStickerMood = firstStickerMood,
        secondStickerMood = secondStickerMood,
        stickerUrl = stickerUrl,
    )
