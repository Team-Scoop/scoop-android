package com.hachiware.scoop.domain.template.model

import com.hachiware.scoop.data.template.model.MoodDiscoveryCategoryModel
import com.hachiware.scoop.data.template.model.MoodDiscoveryItemModel

/** 무드 탐색에 포함된 개별 하위 항목의 이름과 이미지 리소스. */
data class MoodDiscoveryItem(
    val name: String,
    val imageResId: Int,
)

/** 무드 탐색 카테고리 모델. */
data class MoodDiscoveryCategory(
    val keyword: String,
    val backgroundImageResId: Int,
    val items: List<MoodDiscoveryItem>,
)

internal fun MoodDiscoveryItemModel.toMoodDiscoveryItem(): MoodDiscoveryItem = MoodDiscoveryItem(
    name = name,
    imageResId = imageResId,
)

internal fun MoodDiscoveryCategoryModel.toMoodDiscoveryCategory(): MoodDiscoveryCategory = MoodDiscoveryCategory(
    keyword = keyword,
    backgroundImageResId = backgroundImageResId,
    items = items.map { item -> item.toMoodDiscoveryItem() },
)
