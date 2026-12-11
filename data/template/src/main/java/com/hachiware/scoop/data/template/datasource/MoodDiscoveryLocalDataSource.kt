package com.hachiware.scoop.data.template.datasource

import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.data.template.model.MoodDiscoveryCategoryModel
import com.hachiware.scoop.data.template.model.MoodDiscoveryItemModel

/** 서버 연동 전까지 번들 리소스를 무드 탐색 카테고리 및 하위 아이템으로 제공하는 로컬 데이터소스. */
internal interface MoodDiscoveryLocalDataSource {
    suspend fun getMoodDiscoveryCategories(): List<MoodDiscoveryCategoryModel>
    suspend fun getMoodDiscoveryItems(keyword: String): List<MoodDiscoveryItemModel>
}

internal class DefaultMoodDiscoveryLocalDataSource : MoodDiscoveryLocalDataSource {
    // TODO(resource-owner): 무드 탐색 전용 하위 아이템 이미지 리소스 추가 시 아래 목록을 교체한다.
    private val defaultItems: List<MoodDiscoveryItemModel> = listOf(
        MoodDiscoveryItemModel(
            name = "everyday_cute_bubble",
            imageResId = ResourceR.drawable.everyday_cute_bubble,
        ),
        MoodDiscoveryItemModel(
            name = "everyday_rose_bear",
            imageResId = ResourceR.drawable.everyday_rose_bear,
        ),
        MoodDiscoveryItemModel(
            name = "everyday_bear_character",
            imageResId = ResourceR.drawable.everyday_bear_character,
        ),
        MoodDiscoveryItemModel(
            name = "everyday_bear_character",
            imageResId = ResourceR.drawable.everyday_miss_you_bubble,
        )
    )

    private val categories: List<MoodDiscoveryCategoryModel> = listOf(
        MoodDiscoveryCategoryModel(
            keyword = "일상",
            backgroundImageResId = ResourceR.drawable.mood_background,
            items = defaultItems,
        ),
        MoodDiscoveryCategoryModel(
            keyword = "시크",
            backgroundImageResId = ResourceR.drawable.mood_background,
            items = defaultItems,
        ),
        MoodDiscoveryCategoryModel(
            keyword = "큐티",
            backgroundImageResId = ResourceR.drawable.mood_background,
            items = defaultItems,
        ),
        MoodDiscoveryCategoryModel(
            keyword = "연애",
            backgroundImageResId = ResourceR.drawable.mood_background,
            items = defaultItems,
        ),
    )

    override suspend fun getMoodDiscoveryCategories(): List<MoodDiscoveryCategoryModel> = categories

    override suspend fun getMoodDiscoveryItems(keyword: String): List<MoodDiscoveryItemModel> =
        categories.firstOrNull { category -> category.keyword == keyword }?.items ?: defaultItems
}
