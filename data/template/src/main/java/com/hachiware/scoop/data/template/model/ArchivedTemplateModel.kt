package com.hachiware.scoop.data.template.model

/** 사용자가 보관한 템플릿. 필드는 API 설계서의 템플릿 응답(`id`, `name`, `templateMood`, `templateUrl`)을 따른다. */
data class ArchivedTemplateModel(
    val id: Long,
    val name: String,
    val mood: String,
    val imageUrl: String,
)
