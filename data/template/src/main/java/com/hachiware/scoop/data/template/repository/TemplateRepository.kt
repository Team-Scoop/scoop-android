package com.hachiware.scoop.data.template.repository

import com.hachiware.scoop.data.template.datasource.TemplateLocalDataSource
import com.hachiware.scoop.data.template.model.TemplateCategoryModel

/** 템플릿 키워드와 이미지 목록을 조회하는 저장소 계약. */
interface TemplateRepository {
    suspend fun getTemplateCategories(): List<TemplateCategoryModel>
    suspend fun getTemplateImages(keyword: String): List<Int>
}

internal class DefaultTemplateRepository(
    private val localDataSource: TemplateLocalDataSource,
) : TemplateRepository {
    override suspend fun getTemplateCategories(): List<TemplateCategoryModel> =
        localDataSource.getTemplateCategories()

    override suspend fun getTemplateImages(keyword: String): List<Int> =
        localDataSource.getTemplateImages(keyword = keyword)
}
