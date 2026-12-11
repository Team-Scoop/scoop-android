package com.hachiware.scoop.data.template.model

/** 데이터 레이어에서 관리하는 템플릿 카테고리 모델. */
data class TemplateCategoryModel(
    val keyword: String,
    val imageResIds: List<Int>,
)
