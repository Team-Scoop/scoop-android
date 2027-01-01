package com.hachiware.scoop.feature.archive.demo

import androidx.annotation.DrawableRes
import com.hachiware.scoop.domain.sticker.model.StickerCategory
import com.hachiware.scoop.domain.sticker.model.StickerSubCategory
import com.hachiware.scoop.domain.template.model.TemplateMood
import com.hachiware.scoop.core.resource.R as ResourceR

internal class DemoSticker(
    val id: Long,
    val name: String,
    val category: StickerCategory,
    val subCategory: StickerSubCategory,
    @DrawableRes val imageResId: Int,
)

/** 템플릿에 놓인 스티커. 값의 뜻은 `TemplateStickerPlacementModel`과 같다. */
internal class DemoPlacement(
    stickerId: Long,
    val size: Float,
    val centerX: Float,
    val centerY: Float,
    val rotationDegrees: Float = 0f,
) {
    val sticker: DemoSticker = demoStickers.first { sticker -> sticker.id == stickerId }
}

internal class DemoTemplate(
    val id: Long,
    val name: String,
    val mood: TemplateMood,
    val placements: List<DemoPlacement>,
)

/** 편집 화면의 모든 카테고리 탭에 스티커가 하나 이상 있다. */
internal val demoStickers = listOf(
    DemoSticker(
        id = 1L,
        name = "치와와",
        category = StickerCategory.TRENDING,
        subCategory = StickerSubCategory.MEME,
        imageResId = ResourceR.drawable.animal_chihuahua,
    ),
    DemoSticker(
        id = 2L,
        name = "공룡",
        category = StickerCategory.TRENDING,
        subCategory = StickerSubCategory.TREND,
        imageResId = ResourceR.drawable.pixel_dino,
    ),
    DemoSticker(
        id = 3L,
        name = "클립",
        category = StickerCategory.AESTHETIC,
        subCategory = StickerSubCategory.KITSCH,
        imageResId = ResourceR.drawable.kitsch_chrome_clip,
    ),
    DemoSticker(
        id = 4L,
        name = "체리",
        category = StickerCategory.AESTHETIC,
        subCategory = StickerSubCategory.KITSCH,
        imageResId = ResourceR.drawable.kitsch_chrome_cherries,
    ),
    DemoSticker(
        id = 5L,
        name = "하트",
        category = StickerCategory.POINT,
        subCategory = StickerSubCategory.HEART,
        imageResId = ResourceR.drawable.kitsch_chrome_heart,
    ),
    DemoSticker(
        id = 6L,
        name = "산타 고양이",
        category = StickerCategory.YEAR_END,
        subCategory = StickerSubCategory.CHRISTMAS,
        imageResId = ResourceR.drawable.holiday_santa_kitten_gift,
    ),
    DemoSticker(
        id = 7L,
        name = "고양이 오너먼트",
        category = StickerCategory.YEAR_END,
        subCategory = StickerSubCategory.TREE,
        imageResId = ResourceR.drawable.holiday_cat_ornament,
    ),
    DemoSticker(
        id = 8L,
        name = "여행 경비",
        category = StickerCategory.ACTIVITY,
        subCategory = StickerSubCategory.TRAVEL,
        imageResId = ResourceR.drawable.trip_paid_myself,
    ),
    DemoSticker(
        id = 9L,
        name = "추억 사진",
        category = StickerCategory.MOMENT,
        subCategory = StickerSubCategory.DATE,
        imageResId = ResourceR.drawable.trip_photo_memories,
    ),
    DemoSticker(
        id = 10L,
        name = "맛집 후기",
        category = StickerCategory.FOOD_AND_PLAY,
        subCategory = StickerSubCategory.RESTAURANT,
        imageResId = ResourceR.drawable.trip_restaurant_review,
    ),
    DemoSticker(
        id = 11L,
        name = "미니멀",
        category = StickerCategory.AESTHETIC,
        subCategory = StickerSubCategory.MINIMAL,
        imageResId = ResourceR.drawable.minimal_2,
    ),
    DemoSticker(
        id = 12L,
        name = "말풍선",
        category = StickerCategory.TEXT,
        subCategory = StickerSubCategory.SPEECH_BUBBLE,
        imageResId = ResourceR.drawable.humor_la_eul_la_bubble,
    ),
    DemoSticker(
        id = 13L,
        name = "근육 개구리",
        category = StickerCategory.TRENDING,
        subCategory = StickerSubCategory.MEME,
        imageResId = ResourceR.drawable.meme_muscular_frog,
    ),
)

/** 편집 화면의 모든 무드 탭에 템플릿이 하나씩 있다. */
internal val demoTemplates = listOf(
    DemoTemplate(
        id = 1L,
        name = "동물",
        mood = TemplateMood.HUMOR,
        placements = listOf(
            DemoPlacement(stickerId = 2L, size = 0.6f, centerX = 0.75f, centerY = 0.25f, rotationDegrees = 15f),
            DemoPlacement(stickerId = 1L, size = 0.5f, centerX = 0.3f, centerY = 0.7f),
        ),
    ),
    DemoTemplate(
        id = 2L,
        name = "크롬",
        mood = TemplateMood.KITSCH,
        placements = listOf(
            DemoPlacement(stickerId = 5L, size = 0.7f, centerX = 0.5f, centerY = 0.5f),
            DemoPlacement(stickerId = 4L, size = 0.4f, centerX = 0.2f, centerY = 0.2f, rotationDegrees = 30f),
            DemoPlacement(stickerId = 3L, size = 0.4f, centerX = 0.8f, centerY = 0.8f, rotationDegrees = -30f),
        ),
    ),
    DemoTemplate(
        id = 3L,
        name = "크리스마스",
        mood = TemplateMood.YEAR_END,
        placements = listOf(
            DemoPlacement(stickerId = 6L, size = 0.6f, centerX = 0.3f, centerY = 0.72f),
            DemoPlacement(stickerId = 7L, size = 0.5f, centerX = 0.75f, centerY = 0.2f, rotationDegrees = 10f),
        ),
    ),
    DemoTemplate(
        id = 4L,
        name = "여행 기록",
        mood = TemplateMood.TRAVEL,
        placements = listOf(
            DemoPlacement(stickerId = 9L, size = 0.8f, centerX = 0.5f, centerY = 0.15f),
            DemoPlacement(stickerId = 10L, size = 0.6f, centerX = 0.3f, centerY = 0.6f, rotationDegrees = -10f),
            DemoPlacement(stickerId = 8L, size = 0.6f, centerX = 0.7f, centerY = 0.82f, rotationDegrees = 10f),
        ),
    ),
    DemoTemplate(
        id = 5L,
        name = "미니멀",
        mood = TemplateMood.MINIMAL,
        placements = listOf(
            DemoPlacement(stickerId = 11L, size = 1f, centerX = 0.75f, centerY = 0.8f),
        ),
    ),
    DemoTemplate(
        id = 6L,
        name = "개구리",
        mood = TemplateMood.MEME,
        placements = listOf(
            DemoPlacement(stickerId = 13L, size = 0.8f, centerX = 0.4f, centerY = 0.7f),
            DemoPlacement(stickerId = 12L, size = 0.4f, centerX = 0.75f, centerY = 0.25f),
        ),
    ),
)

/** 보관한 것만 최근에 보관한 순서로 적는다. */
internal val demoSavedStickerIds = listOf(5L, 4L, 3L, 2L, 1L)
internal val demoSavedTemplateIds = listOf(2L, 1L)
