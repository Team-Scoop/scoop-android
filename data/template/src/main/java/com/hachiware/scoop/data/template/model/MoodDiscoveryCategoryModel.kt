package com.hachiware.scoop.data.template.model

/** 무드 탐색에 포함된 개별 하위 항목의 이름과 이미지 리소스. */
data class MoodDiscoveryItemModel(
    val name: String,
    val imageResId: Int,
)

/** 데이터 레이어에서 관리하는 무드 탐색 카테고리 모델. */
data class MoodDiscoveryCategoryModel(
    val keyword: String,
    val backgroundImageResId: Int,
    val items: List<MoodDiscoveryItemModel>,
)
