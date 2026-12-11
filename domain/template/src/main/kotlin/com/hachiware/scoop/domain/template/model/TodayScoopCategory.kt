package com.hachiware.scoop.domain.template.model

import com.hachiware.scoop.data.template.model.TodayScoopCategoryModel
import com.hachiware.scoop.data.template.model.TodayScoopItemModel

/** 오늘의 한 스쿱에 포함된 개별 항목의 이름과 이미지 리소스. */
data class TodayScoopItem(
    val name: String,
    val imageResId: Int,
)

/** 오늘의 한 스쿱 카테고리 모델. */
data class TodayScoopCategory(
    val keyword: String,
    val items: List<TodayScoopItem>,
)

internal fun TodayScoopItemModel.toTodayScoopItem(): TodayScoopItem = TodayScoopItem(
    name = name,
    imageResId = imageResId,
)

internal fun TodayScoopCategoryModel.toTodayScoopCategory(): TodayScoopCategory = TodayScoopCategory(
    keyword = keyword,
    items = items.map { item -> item.toTodayScoopItem() },
)
