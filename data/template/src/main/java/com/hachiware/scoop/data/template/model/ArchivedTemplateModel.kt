package com.hachiware.scoop.data.template.model

import com.hachiware.scoop.data.template.remote.TemplateResponse
import com.hachiware.scoop.data.template.remote.TemplateStickerResponse

/** 사용자가 보관한 템플릿. */
data class ArchivedTemplateModel(
    val id: Long,
    val name: String,
    val mood: String,
    val imageUrl: String,
)

/** 보관한 템플릿에 적용된 스티커. */
data class ArchivedTemplateStickerModel(
    val id: Long,
    val name: String,
    val firstMood: String,
    val secondMood: String,
    val imageUrl: String,
)

internal fun TemplateResponse.toArchivedTemplateModel(): ArchivedTemplateModel = ArchivedTemplateModel(
    id = id,
    name = name,
    mood = templateMood,
    imageUrl = templateUrl,
)

internal fun TemplateStickerResponse.toArchivedTemplateStickerModel(): ArchivedTemplateStickerModel =
    ArchivedTemplateStickerModel(
        id = id,
        name = name,
        firstMood = firstStickerMood,
        secondMood = secondStickerMood,
        imageUrl = stickerUrl,
    )
