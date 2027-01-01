package com.hachiware.scoop.feature.archive.demo

import android.content.Context
import androidx.annotation.DrawableRes
import com.hachiware.scoop.data.sticker.model.SavedStickerModel
import com.hachiware.scoop.data.sticker.model.StickerItemModel
import com.hachiware.scoop.data.sticker.repository.SavedStickerRepository
import com.hachiware.scoop.data.sticker.repository.StickerCatalogRepository
import com.hachiware.scoop.data.template.model.ArchivedTemplateModel
import com.hachiware.scoop.data.template.model.ArchivedTemplateStickerModel
import com.hachiware.scoop.data.template.model.HomeTemplateModel
import com.hachiware.scoop.data.template.model.MoodTemplatesGroupModel
import com.hachiware.scoop.data.template.model.TemplateDetailStickerModel
import com.hachiware.scoop.data.template.model.TemplateStickerPlacementModel
import com.hachiware.scoop.data.template.repository.TemplateRepository
import com.hachiware.scoop.domain.sticker.usecase.GetSavedStickersUseCase
import com.hachiware.scoop.domain.sticker.usecase.GetStickersUseCase
import com.hachiware.scoop.domain.sticker.usecase.RemoveSavedStickersUseCase
import com.hachiware.scoop.domain.template.usecase.GetArchivedTemplateStickersUseCase
import com.hachiware.scoop.domain.template.usecase.GetArchivedTemplatesUseCase
import com.hachiware.scoop.domain.template.usecase.GetTemplateDetailStickersUseCase
import com.hachiware.scoop.domain.template.usecase.GetTemplateStickerPlacementsUseCase
import com.hachiware.scoop.domain.template.usecase.GetTemplatesByMoodsUseCase
import com.hachiware.scoop.domain.template.usecase.RemoveArchivedTemplatesUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 데모에는 로그인이 없어 보관함 API를 호출할 수 없으므로, 앱에 담긴 이미지를 보관한 항목으로 제공한다.
 *
 * 사용 횟수는 본 앱처럼 기기에 저장되므로, 스티커를 복사하거나 사진에 쓰면 '자주 사용한 순'에 반영된다.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object DemoArchiveModule {
    @Provides
    fun provideGetSavedStickersUseCase(repository: DemoSavedStickerRepository): GetSavedStickersUseCase =
        GetSavedStickersUseCase(repository = repository)

    @Provides
    fun provideRemoveSavedStickersUseCase(repository: DemoSavedStickerRepository): RemoveSavedStickersUseCase =
        RemoveSavedStickersUseCase(repository = repository)

    @Provides
    fun provideGetArchivedTemplatesUseCase(repository: DemoTemplateRepository): GetArchivedTemplatesUseCase =
        GetArchivedTemplatesUseCase(repository = repository)

    @Provides
    fun provideGetArchivedTemplateStickersUseCase(
        repository: DemoTemplateRepository,
    ): GetArchivedTemplateStickersUseCase = GetArchivedTemplateStickersUseCase(repository = repository)

    @Provides
    fun provideRemoveArchivedTemplatesUseCase(repository: DemoTemplateRepository): RemoveArchivedTemplatesUseCase =
        RemoveArchivedTemplatesUseCase(repository = repository)

    // 아래는 보관함에서 연 편집 화면이 쓴다.
    @Provides
    fun provideGetStickersUseCase(repository: DemoStickerCatalogRepository): GetStickersUseCase =
        GetStickersUseCase(repository = repository)

    @Provides
    fun provideGetTemplatesByMoodsUseCase(repository: DemoTemplateRepository): GetTemplatesByMoodsUseCase =
        GetTemplatesByMoodsUseCase(repository = repository)

    @Provides
    fun provideGetTemplateStickerPlacementsUseCase(
        repository: DemoTemplateRepository,
    ): GetTemplateStickerPlacementsUseCase = GetTemplateStickerPlacementsUseCase(repository = repository)

    @Provides
    fun provideGetTemplateDetailStickersUseCase(
        repository: DemoTemplateRepository,
    ): GetTemplateDetailStickersUseCase = GetTemplateDetailStickersUseCase(repository = repository)
}

@Singleton
internal class DemoSavedStickerRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    repository: SavedStickerRepository,
) : SavedStickerRepository by repository {
    private var stickers = demoSavedStickerIds.map { id -> demoStickers.first { sticker -> sticker.id == id } }

    override suspend fun getSavedStickers(oldestFirst: Boolean): List<SavedStickerModel> =
        (if (oldestFirst) stickers.asReversed() else stickers).map { sticker ->
            SavedStickerModel(
                id = sticker.id,
                name = sticker.name,
                firstMood = "",
                secondMood = "",
                imageUrl = context.resourceUri(imageResId = sticker.imageResId),
            )
        }

    override suspend fun removeSavedStickers(ids: Set<Long>) {
        stickers = stickers.filterNot { sticker -> sticker.id in ids }
    }
}

@Singleton
internal class DemoTemplateRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    repository: TemplateRepository,
) : TemplateRepository by repository {
    private var templates = demoSavedTemplateIds.map { id -> demoTemplates.first { template -> template.id == id } }

    override suspend fun getArchivedTemplates(oldestFirst: Boolean): List<ArchivedTemplateModel> =
        (if (oldestFirst) templates.asReversed() else templates).map { template ->
            ArchivedTemplateModel(
                id = template.id,
                name = template.name,
                mood = template.mood.apiValue,
                imageUrl = template.imageUrl,
            )
        }

    override suspend fun getArchivedTemplateStickers(templateId: Long): List<ArchivedTemplateStickerModel> =
        placements(templateId = templateId).map { placement ->
            val sticker = placement.sticker
            ArchivedTemplateStickerModel(
                id = sticker.id,
                name = sticker.name,
                firstMood = "",
                secondMood = "",
                imageUrl = context.resourceUri(imageResId = sticker.imageResId),
            )
        }

    override suspend fun removeArchivedTemplates(ids: Set<Long>) {
        templates = templates.filterNot { template -> template.id in ids }
    }

    override suspend fun getTemplatesByMoods(moodApiValues: List<String>): List<MoodTemplatesGroupModel> =
        moodApiValues.map { mood ->
            MoodTemplatesGroupModel(
                templateMood = mood,
                templates = demoTemplates.filter { template -> template.mood.apiValue == mood }.map { template ->
                    HomeTemplateModel(
                        id = template.id,
                        name = template.name,
                        templateMood = mood,
                        templateUrl = template.imageUrl,
                    )
                },
            )
        }

    override suspend fun getTemplateStickerPlacements(templateId: Long): List<TemplateStickerPlacementModel> =
        placements(templateId = templateId).map { placement ->
            TemplateStickerPlacementModel(
                imageUrl = context.resourceUri(imageResId = placement.sticker.imageResId),
                size = placement.size,
                centerX = placement.centerX,
                centerY = placement.centerY,
                rotationDegrees = placement.rotationDegrees,
            )
        }

    override suspend fun getTemplateDetailStickers(templateId: Long): List<TemplateDetailStickerModel> =
        placements(templateId = templateId).map { placement ->
            val sticker = placement.sticker
            TemplateDetailStickerModel(
                id = sticker.id,
                name = sticker.name,
                firstStickerMood = sticker.category.apiValue,
                secondStickerMood = sticker.subCategory.apiValue,
                stickerUrl = context.resourceUri(imageResId = sticker.imageResId),
            )
        }

    private fun placements(templateId: Long): List<DemoPlacement> =
        demoTemplates.first { template -> template.id == templateId }.placements

    /** 템플릿 전체 이미지가 없어 첫 스티커로 대신한다. */
    private val DemoTemplate.imageUrl: String
        get() = context.resourceUri(imageResId = placements.first().sticker.imageResId)
}

internal class DemoStickerCatalogRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : StickerCatalogRepository {
    override suspend fun getStickers(): List<StickerItemModel> = demoStickers.map { sticker ->
        StickerItemModel(
            id = sticker.id,
            name = sticker.name,
            firstStickerMood = sticker.category.apiValue,
            secondStickerMood = sticker.subCategory.apiValue,
            stickerUrl = context.resourceUri(imageResId = sticker.imageResId),
        )
    }
}

/** 보관함이 편집기에 리소스로 넘길 수 있는 형식의 주소. */
private fun Context.resourceUri(@DrawableRes imageResId: Int): String = "android.resource://$packageName/$imageResId"
