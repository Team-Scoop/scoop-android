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

    // TODO(resource-owner): 키치 스티커 전용 리소스 추가 시 아래 목록을 교체한다.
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
        "일상" to defaultStickers,
        "여행" to defaultStickers,
        "날씨" to defaultStickers,
        "미니멀" to defaultStickers,
        "트렌드" to defaultStickers,
        "유머" to defaultStickers,
        "키치" to kitschStickers,
        "러블리" to defaultStickers,
        "빈티지" to defaultStickers,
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
