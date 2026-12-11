package com.hachiware.scoop.data.template.model

/** 오늘의 스쿱에 포함된 개별 항목의 이름과 이미지 리소스. */
data class TodayScoopItemModel(
    val name: String,
    val imageResId: Int,
)

/** 데이터 레이어에서 관리하는 오늘의 스쿱 카테고리 모델. */
data class TodayScoopCategoryModel(
    val keyword: String,
    val items: List<TodayScoopItemModel>,
)
