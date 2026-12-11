package com.hachiware.scoop.domain.template.model

import com.hachiware.scoop.data.template.model.TemplateCategoryModel

/** 템플릿 키워드와 해당 템플릿의 대표 이미지 리소스 목록. */
data class TemplateCategory(
    val keyword: String,
    val imageResIds: List<Int>,
)

internal fun TemplateCategoryModel.toTemplateCategory(): TemplateCategory = TemplateCategory(
    keyword = keyword,
    imageResIds = imageResIds,
)
