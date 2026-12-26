package com.hachiware.scoop.feature.sticker.impl.contract

import androidx.compose.runtime.Immutable
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.domain.sticker.model.StickerCategory
import com.hachiware.scoop.domain.template.model.TemplateCategory

/** 스티커 탭의 카테고리별 가로 리스트에 표출되는 개별 스티커 프리뷰 아이템. */
@Immutable
internal data class StickerPreviewUiItem(
    val id: String,
    val name: String,
    val imageResId: Int,
    val imageUrl: String? = null,
)

/** 스티커 탭의 depth 1 카테고리 섹션 UI 모델. */
@Immutable
internal data class StickerCategorySectionUiModel(
    val category: StickerCategory,
    val stickers: List<StickerPreviewUiItem>,
)

/** 스티커 화면의 UI 상태. */
@Immutable
internal data class StickerUiState(
    val categorySections: List<StickerCategorySectionUiModel> = DefaultStickerCategorySections,
    val categories: List<TemplateCategory> = emptyList(),
    val selectedCategoryIndex: Int = 3, // 기존 버전(StickerPreviousVerScreen) 호환용
)

private fun dummySection(
    category: StickerCategory,
    items: List<Pair<String, Int>>,
): StickerCategorySectionUiModel = StickerCategorySectionUiModel(
    category = category,
    stickers = items.mapIndexed { index, (name, imageResId) ->
        StickerPreviewUiItem(
            id = "${category.apiValue}_$index",
            name = name,
            imageResId = imageResId,
        )
    },
)

/** 서버 스티커 API 연동 전까지 `:core:resource` 번들 리소스로 구성하는 기본 섹션 목록. */
internal val DefaultStickerCategorySections: List<StickerCategorySectionUiModel> = listOf(
    dummySection(
        category = StickerCategory.TRENDING,
        items = listOf(
            "느좋" to ResourceR.drawable.humor_good_vibes,
            "무도" to ResourceR.drawable.humor_skull_x100,
            "라을라" to ResourceR.drawable.humor_la_eul_la_bubble,
            "할 수 있다" to ResourceR.drawable.meme_can_do_sign,
            "근육 개구리" to ResourceR.drawable.meme_muscular_frog,
            "핑크 하트" to ResourceR.drawable.meme_pink_heart,
            "포효 고양이" to ResourceR.drawable.minecraft_yelling_cat,
            "체력 하트" to ResourceR.drawable.minecraft_health_hearts,
        ),
    ),
    dummySection(
        category = StickerCategory.YEAR_END,
        items = listOf(
            "산타 고양이 선물" to ResourceR.drawable.holiday_santa_kitten_gift,
            "오너먼트 고양이" to ResourceR.drawable.holiday_cat_ornament,
            "산타 고양이" to ResourceR.drawable.christmas_santa_cat,
            "크리스마스 오너먼트" to ResourceR.drawable.christmas_cat_ornament,
            "산타 햄스터" to ResourceR.drawable.christmas_santa_hamster,
            "실바니안 듀오" to ResourceR.drawable.holiday_sylvanian_duo,
            "연말 고양이" to ResourceR.drawable.yearend_cat,
            "연말 실바니안" to ResourceR.drawable.yearend_sylvanian,
        ),
    ),
    dummySection(
        category = StickerCategory.ACTIVITY,
        items = listOf(
            "출발 말풍선" to ResourceR.drawable.trip_departure_bubble,
            "여행 사진" to ResourceR.drawable.trip_photo_memories,
            "내돈내산" to ResourceR.drawable.trip_paid_myself,
            "인생맛집" to ResourceR.drawable.trip_restaurant_review,
            "치와와" to ResourceR.drawable.animal_chihuahua,
            "졸린 강아지" to ResourceR.drawable.animal_sleepy_puppy,
            "복슬 강아지" to ResourceR.drawable.animal_fluffy_white_dog,
            "포메라니안" to ResourceR.drawable.dog_pomeranian,
        ),
    ),
    dummySection(
        category = StickerCategory.MOMENT,
        items = listOf(
            "일상 곰" to ResourceR.drawable.everyday_bear_character,
            "장미 곰" to ResourceR.drawable.everyday_rose_bear,
            "보고싶어 말풍선" to ResourceR.drawable.everyday_miss_you_bubble,
            "귀여워 말풍선" to ResourceR.drawable.everyday_cute_bubble,
            "클로버 강아지" to ResourceR.drawable.dog_with_clover,
            "식빵 강아지" to ResourceR.drawable.dog_bread_costume,
            "픽셀 공룡" to ResourceR.drawable.pixel_dino,
            "픽셀 흰 고양이" to ResourceR.drawable.pixel_white_cat,
        ),
    ),
    dummySection(
        category = StickerCategory.FOOD_AND_PLAY,
        items = listOf(
            "인생맛집" to ResourceR.drawable.trip_restaurant_review,
            "내돈내산" to ResourceR.drawable.trip_paid_myself,
            "사과" to ResourceR.drawable.minimal_1,
            "식빵" to ResourceR.drawable.minimal_2,
            "별 쿠키" to ResourceR.drawable.minimal_3,
            "크롬 체리" to ResourceR.drawable.kitsch_chrome_cherries,
            "식빵 강아지" to ResourceR.drawable.dog_bread_costume,
            "여행 사진" to ResourceR.drawable.trip_photo_memories,
        ),
    ),
    dummySection(
        category = StickerCategory.AESTHETIC,
        items = listOf(
            "사과" to ResourceR.drawable.minimal_1,
            "식빵" to ResourceR.drawable.minimal_2,
            "별 쿠키" to ResourceR.drawable.minimal_3,
            "크롬 하트" to ResourceR.drawable.kitsch_chrome_heart,
            "크롬 체리" to ResourceR.drawable.kitsch_chrome_cherries,
            "크롬 집게" to ResourceR.drawable.kitsch_chrome_clip,
            "픽셀 검정 고양이" to ResourceR.drawable.pixel_black_cat,
            "픽셀 공룡" to ResourceR.drawable.pixel_dino,
        ),
    ),
    dummySection(
        category = StickerCategory.TEXT,
        items = listOf(
            "라을라" to ResourceR.drawable.humor_la_eul_la_bubble,
            "느좋" to ResourceR.drawable.humor_good_vibes,
            "보고싶어" to ResourceR.drawable.everyday_miss_you_bubble,
            "귀여워" to ResourceR.drawable.everyday_cute_bubble,
            "출발" to ResourceR.drawable.trip_departure_bubble,
            "할 수 있다" to ResourceR.drawable.meme_can_do_sign,
            "내돈내산" to ResourceR.drawable.trip_paid_myself,
            "인생맛집" to ResourceR.drawable.trip_restaurant_review,
        ),
    ),
    dummySection(
        category = StickerCategory.POINT,
        items = listOf(
            "크롬 하트" to ResourceR.drawable.kitsch_chrome_heart,
            "핑크 하트" to ResourceR.drawable.meme_pink_heart,
            "체력 하트" to ResourceR.drawable.minecraft_health_hearts,
            "크롬 체리" to ResourceR.drawable.kitsch_chrome_cherries,
            "크롬 집게" to ResourceR.drawable.kitsch_chrome_clip,
            "별 쿠키" to ResourceR.drawable.minimal_3,
            "오너먼트 고양이" to ResourceR.drawable.holiday_cat_ornament,
            "클로버 강아지" to ResourceR.drawable.dog_with_clover,
        ),
    ),
    dummySection(
        category = StickerCategory.ME,
        items = listOf(
            "치와와" to ResourceR.drawable.animal_chihuahua,
            "포메라니안" to ResourceR.drawable.dog_pomeranian,
            "일상 곰" to ResourceR.drawable.everyday_bear_character,
            "픽셀 흰 고양이" to ResourceR.drawable.pixel_white_cat,
            "픽셀 검정 고양이" to ResourceR.drawable.pixel_black_cat,
            "크롬 하트" to ResourceR.drawable.kitsch_chrome_heart,
            "사과" to ResourceR.drawable.minimal_1,
            "느좋" to ResourceR.drawable.humor_good_vibes,
        ),
    ),
)
