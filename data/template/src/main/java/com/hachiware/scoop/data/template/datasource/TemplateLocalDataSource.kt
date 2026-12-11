package com.hachiware.scoop.data.template.datasource

import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.data.template.model.TemplateCategoryModel
import com.hachiware.scoop.data.template.model.TemplateStickerModel

/** 서버 연동 전까지 번들 리소스를 키워드별 템플릿 스티커로 제공하는 로컬 데이터소스. */
internal interface TemplateLocalDataSource {
    suspend fun getTemplateCategories(): List<TemplateCategoryModel>
    suspend fun getTemplateStickers(keyword: String): List<TemplateStickerModel>
}

internal class DefaultTemplateLocalDataSource : TemplateLocalDataSource {
    private val defaultStickers: List<TemplateStickerModel> = listOf(
        TemplateStickerModel(
            name = "사과",
            imageResId = ResourceR.drawable.minimal_1,
        ),
        TemplateStickerModel(
            name = "식빵",
            imageResId = ResourceR.drawable.minimal_2,
        ),
        TemplateStickerModel(
            name = "별모양 쿠키",
            imageResId = ResourceR.drawable.minimal_3,
        ),
    )

    private val yearEndStickers: List<TemplateStickerModel> = listOf(
        TemplateStickerModel(
            name = "고양이",
            imageResId = ResourceR.drawable.yearend_cat,
        ),
        TemplateStickerModel(
            name = "동그라미",
            imageResId = ResourceR.drawable.yearend_circle,
        ),
        TemplateStickerModel(
            name = "실바니안",
            imageResId = ResourceR.drawable.yearend_sylvanian,
        ),
    )

    private val tripStickers: List<TemplateStickerModel> = listOf(
        TemplateStickerModel(
            name = "내돈내산",
            imageResId = ResourceR.drawable.trip_money,
        ),
        TemplateStickerModel(
            name = "인생맛집",
            imageResId = ResourceR.drawable.trip_tasty,
        ),
        TemplateStickerModel(
            name = "사진",
            imageResId = ResourceR.drawable.trip_photo,
        ),
    )

    private val animalStickers: List<TemplateStickerModel> = listOf(
        TemplateStickerModel(
            name = "치와와",
            imageResId = ResourceR.drawable.animal_wawa,
        ),
        TemplateStickerModel(
            name = "갈색강아지",
            imageResId = ResourceR.drawable.animal_brown_dog,
        ),
        TemplateStickerModel(
            name = "흰색강아지",
            imageResId = ResourceR.drawable.animal_white_dog,
        ),
    )

    private val humorStickers: List<TemplateStickerModel> = listOf(
        TemplateStickerModel(
            name = "라을라",
            imageResId = ResourceR.drawable.humor_ra,
        ),
        TemplateStickerModel(
            name = "무도",
            imageResId = ResourceR.drawable.humor_100,
        ),
        TemplateStickerModel(
            name = "느좋",
            imageResId = ResourceR.drawable.humor_feel,
        ),
    )

    private val pixelStickers: List<TemplateStickerModel> = listOf(
        TemplateStickerModel(
            name = "공룡",
            imageResId = ResourceR.drawable.pixel_dino,
        ),
        TemplateStickerModel(
            name = "검고",
            imageResId = ResourceR.drawable.pixel_black_cat,
        ),
        TemplateStickerModel(
            name = "흰고",
            imageResId = ResourceR.drawable.pixel_white_cat,
        ),
    )

    private val kitschStickers: List<TemplateStickerModel> = listOf(
        TemplateStickerModel(
            name = "하트",
            imageResId = ResourceR.drawable.chrome_heart,
        ),
        TemplateStickerModel(
            name = "체리",
            imageResId = ResourceR.drawable.chrome_cherries,
        ),
        TemplateStickerModel(
            name = "집게",
            imageResId = ResourceR.drawable.chrome_binder_clip,
        ),
    )

    private val stickersByKeyword: Map<String, List<TemplateStickerModel>> = mapOf(
        "연말" to yearEndStickers,
        "여행" to tripStickers,
        "동물" to animalStickers,
        "유머" to humorStickers,
        "픽셀" to pixelStickers,
        "미니멀" to defaultStickers,
        "키치" to kitschStickers
    )

    override suspend fun getTemplateCategories(): List<TemplateCategoryModel> =
        stickersByKeyword.map { (keyword, stickers) ->
            TemplateCategoryModel(
                keyword = keyword,
                stickers = stickers,
            )
        }

    override suspend fun getTemplateStickers(keyword: String): List<TemplateStickerModel> =
        stickersByKeyword[keyword] ?: defaultStickers
}
