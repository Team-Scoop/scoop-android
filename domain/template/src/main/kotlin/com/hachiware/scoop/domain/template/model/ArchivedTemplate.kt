package com.hachiware.scoop.domain.template.model

import com.hachiware.scoop.data.template.model.ArchivedTemplateModel

/** 사용자가 보관한 템플릿. */
data class ArchivedTemplate(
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
)
