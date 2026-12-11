package com.hachiware.scoop.data.template.datasource

import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.data.template.model.TemplateCategoryModel

/** 서버 연동 전까지 번들 리소스를 키워드별 템플릿 이미지로 제공하는 로컬 데이터소스. */
internal interface TemplateLocalDataSource {
    suspend fun getTemplateCategories(): List<TemplateCategoryModel>
    suspend fun getTemplateImages(keyword: String): List<Int>
}

internal class DefaultTemplateLocalDataSource : TemplateLocalDataSource {
    private val defaultImages: List<Int> = listOf(
        ResourceR.drawable.minimal_1,
        ResourceR.drawable.minimal_2,
        ResourceR.drawable.minimal_3,
    )

    private val defaultKeywords: List<String> = listOf(
        "일상",
        "여행",
        "날씨",
        "미니멀",
        "트렌드",
        "유머",
        "키치",
        "러블리",
        "빈티지",
    )

    override suspend fun getTemplateCategories(): List<TemplateCategoryModel> =
        defaultKeywords.map { keyword ->
            TemplateCategoryModel(
                keyword = keyword,
                imageResIds = defaultImages,
            )
        }

    override suspend fun getTemplateImages(keyword: String): List<Int> = defaultImages
}
