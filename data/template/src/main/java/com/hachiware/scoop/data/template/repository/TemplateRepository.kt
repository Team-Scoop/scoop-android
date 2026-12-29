package com.hachiware.scoop.data.template.repository

import com.hachiware.scoop.data.template.datasource.MoodDiscoveryLocalDataSource
import com.hachiware.scoop.data.template.datasource.StickerRecommendLocalDataSource
import com.hachiware.scoop.data.template.datasource.TemplateLocalDataSource
import com.hachiware.scoop.data.template.datasource.TodayScoopLocalDataSource
import com.hachiware.scoop.data.template.model.ArchivedTemplateModel
import com.hachiware.scoop.data.template.model.ArchivedTemplateStickerModel
import com.hachiware.scoop.data.template.model.HomeTemplateModel
import com.hachiware.scoop.data.template.model.MoodDiscoveryCategoryModel
import com.hachiware.scoop.data.template.model.MoodTemplatesGroupModel
import com.hachiware.scoop.data.template.model.TemplateCategoryModel
import com.hachiware.scoop.data.template.model.TemplateDetailStickerModel
import com.hachiware.scoop.data.template.model.TemplateStickerModel
import com.hachiware.scoop.data.template.model.TemplateStickerPlacementModel
import com.hachiware.scoop.data.template.model.TodayScoopCategoryModel
import com.hachiware.scoop.data.template.model.toArchivedTemplateModel
import com.hachiware.scoop.data.template.model.toArchivedTemplateStickerModel
import com.hachiware.scoop.data.template.model.toHomeTemplateModel
import com.hachiware.scoop.data.template.model.toMoodTemplatesGroupModel
import com.hachiware.scoop.data.template.model.toTemplateDetailStickerModel
import com.hachiware.scoop.data.template.model.toTemplateStickerPlacementModel
import com.hachiware.scoop.data.template.remote.InventoryTemplateApi
import com.hachiware.scoop.data.template.remote.TemplateApi
import com.hachiware.scoop.data.template.remote.TemplateSaveRequest

private const val LatestSort = "LATEST"
private const val OldestSort = "OLDEST"

/** 템플릿 키워드와 스티커 목록을 조회하는 저장소 계약. */
interface TemplateRepository {
    suspend fun getRecommendedTemplates(size: Int): List<HomeTemplateModel>
    suspend fun getTemplatesByMoods(moodApiValues: List<String>): List<MoodTemplatesGroupModel>
    suspend fun getTemplateDetailStickers(templateId: Long): List<TemplateDetailStickerModel>
    suspend fun getTemplateCategories(): List<TemplateCategoryModel>
    suspend fun getTemplateStickers(keyword: String): List<TemplateStickerModel>
    suspend fun getTodayScoopCategories(): List<TodayScoopCategoryModel>
    suspend fun getMoodDiscoveryCategories(): List<MoodDiscoveryCategoryModel>
    suspend fun getStickerRecommendImages(): List<Int>

    /** 보관한 시각 순서로 반환한다. [oldestFirst]가 `false`면 최근에 보관한 것이 앞에 온다. */
    suspend fun getArchivedTemplates(oldestFirst: Boolean): List<ArchivedTemplateModel>
    suspend fun isTemplateSaved(templateId: Long): Boolean
    suspend fun saveArchivedTemplate(templateId: Long)
    suspend fun removeArchivedTemplates(ids: Set<Long>)
    suspend fun getArchivedTemplateStickers(templateId: Long): List<ArchivedTemplateStickerModel>
    suspend fun getTemplateStickerPlacements(templateId: Long): List<TemplateStickerPlacementModel>
}

internal class DefaultTemplateRepository(
    private val templateApi: TemplateApi,
    private val inventoryTemplateApi: InventoryTemplateApi,
    private val localDataSource: TemplateLocalDataSource,
    private val todayScoopLocalDataSource: TodayScoopLocalDataSource,
    private val moodDiscoveryLocalDataSource: MoodDiscoveryLocalDataSource,
    private val stickerRecommendLocalDataSource: StickerRecommendLocalDataSource,
) : TemplateRepository {
    override suspend fun getRecommendedTemplates(size: Int): List<HomeTemplateModel> =
        templateApi.getRecommendedTemplates(size = size)
            .map { response -> response.toHomeTemplateModel() }

    override suspend fun getTemplatesByMoods(
        moodApiValues: List<String>,
    ): List<MoodTemplatesGroupModel> {
        if (moodApiValues.isEmpty()) return emptyList()
        return templateApi.getTemplatesByMoods(
            moods = moodApiValues.joinToString(separator = ","),
        ).map { response -> response.toMoodTemplatesGroupModel() }
    }

    override suspend fun getTemplateDetailStickers(
        templateId: Long,
    ): List<TemplateDetailStickerModel> =
        templateApi.getTemplateStickers(id = templateId)
            .map { response -> response.toTemplateDetailStickerModel() }

    override suspend fun getTemplateCategories(): List<TemplateCategoryModel> =
        localDataSource.getTemplateCategories()

    override suspend fun getTemplateStickers(keyword: String): List<TemplateStickerModel> =
        localDataSource.getTemplateStickers(keyword = keyword)

    override suspend fun getTodayScoopCategories(): List<TodayScoopCategoryModel> =
        todayScoopLocalDataSource.getTodayScoopCategories()

    override suspend fun getMoodDiscoveryCategories(): List<MoodDiscoveryCategoryModel> =
        moodDiscoveryLocalDataSource.getMoodDiscoveryCategories()

    override suspend fun getStickerRecommendImages(): List<Int> =
        stickerRecommendLocalDataSource.getStickerRecommendImages()

    override suspend fun getArchivedTemplates(oldestFirst: Boolean): List<ArchivedTemplateModel> =
        inventoryTemplateApi.getTemplates(sort = if (oldestFirst) OldestSort else LatestSort)
            .map { response -> response.toArchivedTemplateModel() }

    override suspend fun isTemplateSaved(templateId: Long): Boolean =
        inventoryTemplateApi.isTemplateSaved(templateId = templateId).saved

    override suspend fun saveArchivedTemplate(templateId: Long) {
        inventoryTemplateApi.saveTemplate(
            request = TemplateSaveRequest(templateId = templateId),
        )
    }

    override suspend fun removeArchivedTemplates(ids: Set<Long>) {
        if (ids.isEmpty()) return
        inventoryTemplateApi.removeTemplates(ids = ids.joinToString(separator = ","))
    }

    override suspend fun getArchivedTemplateStickers(templateId: Long): List<ArchivedTemplateStickerModel> =
        templateApi.getTemplateStickers(id = templateId)
            .map { response -> response.toArchivedTemplateStickerModel() }

    override suspend fun getTemplateStickerPlacements(templateId: Long): List<TemplateStickerPlacementModel> =
        templateApi.getTemplateStickerLocations(id = templateId)
            .map { response -> response.toTemplateStickerPlacementModel() }
}
