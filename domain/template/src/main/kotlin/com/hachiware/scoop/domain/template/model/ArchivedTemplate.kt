package com.hachiware.scoop.domain.template.model

import com.hachiware.scoop.data.template.model.ArchivedTemplateModel
import com.hachiware.scoop.data.template.model.ArchivedTemplateStickerModel

/** 사용자가 보관한 템플릿. */
data class ArchivedTemplate(
    val id: Long,
    val name: String,
    val mood: String,
    val imageUrl: String,
)

/** 보관한 템플릿에 적용된 스티커. */
data class ArchivedTemplateSticker(
    val id: Long,
    val name: String,
    val firstMood: String,
    val secondMood: String,
    val imageUrl: String,
)

internal fun ArchivedTemplateModel.toArchivedTemplate(): ArchivedTemplate = ArchivedTemplate(
    id = id,
    name = name,
    mood = mood,
    imageUrl = imageUrl,
)

internal fun ArchivedTemplateStickerModel.toArchivedTemplateSticker(): ArchivedTemplateSticker =
    ArchivedTemplateSticker(
        id = id,
        name = name,
        firstMood = firstMood,
        secondMood = secondMood,
        imageUrl = imageUrl,
    )
