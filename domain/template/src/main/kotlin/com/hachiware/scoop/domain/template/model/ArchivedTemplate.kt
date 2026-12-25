package com.hachiware.scoop.domain.template.model

import com.hachiware.scoop.data.template.model.ArchivedTemplateModel
import com.hachiware.scoop.data.template.model.ArchivedTemplateStickerModel

/** 사용자가 [savedAtMillis]에 보관한 템플릿. */
data class ArchivedTemplate(
    val id: Long,
    val name: String,
    val mood: String,
    val imageUrl: String,
    val savedAtMillis: Long,
)

/** 보관한 템플릿에 적용된 스티커. */
data class ArchivedTemplateSticker(
    val id: Long,
    val name: String,
    val mood: String,
    val imageUrl: String,
)

internal fun ArchivedTemplateModel.toArchivedTemplate(): ArchivedTemplate = ArchivedTemplate(
    id = id,
    name = name,
    mood = mood,
    imageUrl = imageUrl,
    savedAtMillis = savedAtMillis,
)

internal fun ArchivedTemplateStickerModel.toArchivedTemplateSticker(): ArchivedTemplateSticker =
    ArchivedTemplateSticker(
        id = id,
        name = name,
        mood = mood,
        imageUrl = imageUrl,
    )
