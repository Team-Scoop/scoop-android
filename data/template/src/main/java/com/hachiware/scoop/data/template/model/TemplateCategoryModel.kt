package com.hachiware.scoop.data.template.model

/** 템플릿에 포함된 개별 스티커의 이름과 이미지 리소스. */
data class TemplateStickerModel(
    val name: String,
    val imageResId: Int,
)

/** 데이터 레이어에서 관리하는 템플릿 카테고리 모델. */
data class TemplateCategoryModel(
    val keyword: String,
    val stickers: List<TemplateStickerModel>,
)
