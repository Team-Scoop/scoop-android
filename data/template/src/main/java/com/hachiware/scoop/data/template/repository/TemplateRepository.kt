package com.hachiware.scoop.data.template.repository

import com.hachiware.scoop.data.template.datasource.TemplateLocalDataSource
import com.hachiware.scoop.data.template.model.TemplateCategoryModel
import com.hachiware.scoop.data.template.model.TemplateStickerModel

/** 템플릿 키워드와 스티커 목록을 조회하는 저장소 계약. */
interface TemplateRepository {
    suspend fun getTemplateCategories(): List<TemplateCategoryModel>
    suspend fun getTemplateStickers(keyword: String): List<TemplateStickerModel>
}

internal class DefaultTemplateRepository(
    private val localDataSource: TemplateLocalDataSource,
) : TemplateRepository {
    override suspend fun getTemplateCategories(): List<TemplateCategoryModel> =
        localDataSource.getTemplateCategories()

    override suspend fun getTemplateStickers(keyword: String): List<TemplateStickerModel> =
        localDataSource.getTemplateStickers(keyword = keyword)
}
