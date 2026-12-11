package com.hachiware.scoop.data.template.datasource

import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.data.template.model.TodayScoopCategoryModel
import com.hachiware.scoop.data.template.model.TodayScoopItemModel

/** 서버 연동 전까지 번들 리소스를 키워드별 '오늘의 한 스쿱' 항목으로 제공하는 로컬 데이터소스. */
internal interface TodayScoopLocalDataSource {
    suspend fun getTodayScoopCategories(): List<TodayScoopCategoryModel>
    suspend fun getTodayScoopItems(keyword: String): List<TodayScoopItemModel>
}

internal class DefaultTodayScoopLocalDataSource : TodayScoopLocalDataSource {
    // TODO(resource-owner): 오늘의 스쿱 전용 이미지 리소스 추가 시 아래 목록을 교체한다.
    private val defaultItems: List<TodayScoopItemModel> = listOf(
        TodayScoopItemModel(
            name = "샘플",
            imageResId = ResourceR.drawable.demoday_template_card,
        ),
    )

    private val TripItems: List<TodayScoopItemModel> = listOf(
        TodayScoopItemModel(
            name = "trip_photo_memories",
            imageResId = ResourceR.drawable.trip_photo_memories,
        ),
        TodayScoopItemModel(
            name = "trip_paid_myself",
            imageResId = ResourceR.drawable.trip_paid_myself,
        ),
        TodayScoopItemModel(
            name = "trip_departure_bubble",
            imageResId = ResourceR.drawable.trip_departure_bubble,
        )
    )

    private val ChristmasItems: List<TodayScoopItemModel> = listOf(
        TodayScoopItemModel(
            name = "christmas_cat_ornament",
            imageResId = ResourceR.drawable.christmas_cat_ornament,
        ),
        TodayScoopItemModel(
            name = "christmas_santa_cat",
            imageResId = ResourceR.drawable.christmas_santa_cat,
        ),
        TodayScoopItemModel(
            name = "christmas_santa_hamster",
            imageResId = ResourceR.drawable.christmas_santa_hamster,
        )
    )

    private val MemeItems: List<TodayScoopItemModel> = listOf(
        TodayScoopItemModel(
            name = "meme_pink_heart",
            imageResId = ResourceR.drawable.meme_pink_heart,
        ),
        TodayScoopItemModel(
            name = "meme_can_do_sign",
            imageResId = ResourceR.drawable.meme_can_do_sign,
        ),
        TodayScoopItemModel(
            name = "meme_muscular_frog",
            imageResId = ResourceR.drawable.meme_muscular_frog,
        )
    )

    private val MineCraftItems: List<TodayScoopItemModel> = listOf(
        TodayScoopItemModel(
            name = "minecraft_yelling_cat",
            imageResId = ResourceR.drawable.minecraft_yelling_cat,
        ),
        TodayScoopItemModel(
            name = "minecraft_health_hearts",
            imageResId = ResourceR.drawable.minecraft_health_hearts,
        ),
        TodayScoopItemModel(
            name = "minecraft_pixel_dino",
            imageResId = ResourceR.drawable.minecraft_pixel_dino,
        )
    )

    private val DogItems: List<TodayScoopItemModel> = listOf(
        TodayScoopItemModel(
            name = "dog_with_clover",
            imageResId = ResourceR.drawable.dog_with_clover,
        ),
        TodayScoopItemModel(
            name = "dog_bread_costume",
            imageResId = ResourceR.drawable.dog_bread_costume,
        ),
        TodayScoopItemModel(
            name = "dog_pomeranian",
            imageResId = ResourceR.drawable.dog_pomeranian,
        )
    )

    private val itemsByKeyword: Map<String, List<TodayScoopItemModel>> = mapOf(
        "여행 가는 날" to TripItems,
        "크리스마스" to ChristmasItems,
        "요즘은 이런 밈" to MemeItems,
        "마인크래프트" to MineCraftItems,
        "나도있다, 강아지" to DogItems,
    )

    override suspend fun getTodayScoopCategories(): List<TodayScoopCategoryModel> =
        itemsByKeyword.map { (keyword, items) ->
            TodayScoopCategoryModel(
                keyword = keyword,
                items = items,
            )
        }

    override suspend fun getTodayScoopItems(keyword: String): List<TodayScoopItemModel> =
        itemsByKeyword[keyword] ?: defaultItems
}
