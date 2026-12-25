package com.hachiware.scoop.data.template.model

/**
 * 사용자가 보관한 템플릿. 필드는 API 설계서의 템플릿 응답(`id`, `name`, `templateMood`, `templateUrl`)을 따른다.
 *
 * @property savedAtMillis 보관한 시각. 정렬에 쓰려고 mock에 더한 값으로, 아직 응답에는 없다.
 */
data class ArchivedTemplateModel(
    val id: Long,
    val name: String,
    val mood: String,
    val imageUrl: String,
    val savedAtMillis: Long,
)

/** 보관한 템플릿에 적용된 스티커. 필드는 Swagger의 스티커 응답(`id`, `name`, `stickerMood`, `stickerUrl`)을 따른다. */
data class ArchivedTemplateStickerModel(
    val id: Long,
    val name: String,
    val mood: String,
    val imageUrl: String,
)
