package com.hachiware.scoop.feature.edit.demo

import android.content.Context
import androidx.annotation.DrawableRes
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
import com.hachiware.scoop.data.template.repository.TemplateRepository
import com.hachiware.scoop.domain.template.model.TemplateMood
import com.hachiware.scoop.domain.template.usecase.GetArchivedTemplatesUseCase
import com.hachiware.scoop.domain.template.usecase.GetTemplateDetailStickersUseCase
import com.hachiware.scoop.domain.template.usecase.GetTemplateStickerPlacementsUseCase
import com.hachiware.scoop.domain.template.usecase.GetTemplatesByMoodsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.hachiware.scoop.core.resource.R as ResourceR

/** 데모에는 로그인이 없어 템플릿 API를 호출할 수 없으므로, 앱에 담긴 이미지로 만든 템플릿을 제공한다. */
@Module
@InstallIn(SingletonComponent::class)
internal object DemoTemplateModule {
    @Provides
    fun provideGetArchivedTemplatesUseCase(
        @ApplicationContext context: Context,
    ): GetArchivedTemplatesUseCase = GetArchivedTemplatesUseCase(
        repository = DemoTemplateRepository(context = context),
    )

    @Provides
    fun provideGetTemplatesByMoodsUseCase(
        @ApplicationContext context: Context,
    ): GetTemplatesByMoodsUseCase = GetTemplatesByMoodsUseCase(
        repository = DemoTemplateRepository(context = context),
    )

    @Provides
    fun provideGetTemplateDetailStickersUseCase(
        @ApplicationContext context: Context,
    ): GetTemplateDetailStickersUseCase = GetTemplateDetailStickersUseCase(
        repository = DemoTemplateRepository(context = context),
    )

    @Provides
    fun provideGetTemplateStickerPlacementsUseCase(
        @ApplicationContext context: Context,
    ): GetTemplateStickerPlacementsUseCase = GetTemplateStickerPlacementsUseCase(
        repository = DemoTemplateRepository(context = context),
    )
}

private class DemoSticker(
    @DrawableRes val imageResId: Int,
    val size: Float,
    val centerX: Float,
    val centerY: Float,
    val rotationDegrees: Float,
)

private class DemoTemplate(
    val name: String,
    val mood: TemplateMood,
    @DrawableRes val imageResId: Int,
    val stickers: List<DemoSticker>,
)

// 좌표, 배율, 회전 방향을 눈으로 확인할 수 있도록 서로 다른 값으로 놓는다. 크롬 이미지는 원본이 150px로 작아 배율을 키운다.
private val demoTemplates = listOf(
    DemoTemplate(
        name = "크롬",
        mood = TemplateMood.KITSCH,
        imageResId = ResourceR.drawable.chrome_heart,
        stickers = listOf(
            DemoSticker(
                imageResId = ResourceR.drawable.chrome_heart,
                size = 2f,
                centerX = 0.5f,
                centerY = 0.5f,
                rotationDegrees = 0f,
            ),
            DemoSticker(
                imageResId = ResourceR.drawable.chrome_cherries,
                size = 1f,
                centerX = 0.2f,
                centerY = 0.2f,
                rotationDegrees = 30f,
            ),
            DemoSticker(
                imageResId = ResourceR.drawable.chrome_binder_clip,
                size = 1f,
                centerX = 0.8f,
                centerY = 0.8f,
                rotationDegrees = -30f,
            ),
        ),
    ),
    DemoTemplate(
        name = "동물",
        mood = TemplateMood.HUMOR,
        imageResId = ResourceR.drawable.animal_chihuahua,
        stickers = listOf(
            DemoSticker(
                imageResId = ResourceR.drawable.animal_chihuahua,
                size = 0.8f,
                centerX = 0.3f,
                centerY = 0.75f,
                rotationDegrees = 0f,
            ),
            DemoSticker(
                imageResId = ResourceR.drawable.pixel_dino,
                size = 0.6f,
                centerX = 0.75f,
                centerY = 0.25f,
                rotationDegrees = 90f,
            ),
            DemoSticker(
                imageResId = ResourceR.drawable.pixel_dino,
                size = 0.3f,
                centerX = 0.25f,
                centerY = 0.25f,
                rotationDegrees = 0f,
            ),
        ),
    ),
    DemoTemplate(
        name = "크리스마스",
        mood = TemplateMood.YEAR_END,
        imageResId = ResourceR.drawable.holiday_santa_kitten_gift,
        stickers = listOf(
            DemoSticker(
                imageResId = ResourceR.drawable.holiday_santa_kitten_gift,
                size = 0.6f,
                centerX = 0.3f,
                centerY = 0.72f,
                rotationDegrees = 0f,
            ),
            DemoSticker(
                imageResId = ResourceR.drawable.holiday_cat_ornament,
                size = 0.5f,
                centerX = 0.75f,
                centerY = 0.2f,
                rotationDegrees = 10f,
            ),
        ),
    ),
    DemoTemplate(
        name = "여행 기록",
        mood = TemplateMood.TRAVEL,
        imageResId = ResourceR.drawable.trip_photo_memories,
        stickers = listOf(
            DemoSticker(
                imageResId = ResourceR.drawable.trip_photo_memories,
                size = 0.8f,
                centerX = 0.5f,
                centerY = 0.15f,
                rotationDegrees = 0f,
            ),
            DemoSticker(
                imageResId = ResourceR.drawable.trip_restaurant_review,
                size = 0.6f,
                centerX = 0.3f,
                centerY = 0.6f,
                rotationDegrees = -10f,
            ),
            DemoSticker(
                imageResId = ResourceR.drawable.trip_paid_myself,
                size = 0.6f,
                centerX = 0.7f,
                centerY = 0.82f,
                rotationDegrees = 10f,
            ),
        ),
    ),
    DemoTemplate(
        name = "미니멀",
        mood = TemplateMood.MINIMAL,
        imageResId = ResourceR.drawable.minimal_2,
        stickers = listOf(
            DemoSticker(
                imageResId = ResourceR.drawable.minimal_2,
                size = 1f,
                centerX = 0.75f,
                centerY = 0.8f,
                rotationDegrees = 0f,
            ),
        ),
    ),
    DemoTemplate(
        name = "개구리",
        mood = TemplateMood.MEME,
        imageResId = ResourceR.drawable.meme_muscular_frog,
        stickers = listOf(
            DemoSticker(
                imageResId = ResourceR.drawable.meme_muscular_frog,
                size = 0.8f,
                centerX = 0.4f,
                centerY = 0.7f,
                rotationDegrees = 0f,
            ),
            DemoSticker(
                imageResId = ResourceR.drawable.humor_la_eul_la_bubble,
                size = 0.4f,
                centerX = 0.75f,
                centerY = 0.25f,
                rotationDegrees = 0f,
            ),
        ),
    ),
)

private class DemoTemplateRepository(
    private val context: Context,
) : TemplateRepository {
    override suspend fun getArchivedTemplates(oldestFirst: Boolean): List<ArchivedTemplateModel> =
        withContext(context = Dispatchers.IO) {
            val templates = demoTemplates.mapIndexed { index, template ->
                ArchivedTemplateModel(
                    id = index.toLong(),
                    name = template.name,
                    mood = template.mood.apiValue,
                    imageUrl = context.copyResourceToCache(imageResId = template.imageResId),
                )
            }
            if (oldestFirst) templates.asReversed() else templates
        }

    /** 실제 응답처럼 템플릿이 없는 무드는 빈 목록으로 준다. */
    override suspend fun getTemplatesByMoods(moodApiValues: List<String>): List<MoodTemplatesGroupModel> =
        withContext(context = Dispatchers.IO) {
            val templates = demoTemplates.mapIndexed { index, template ->
                HomeTemplateModel(
                    id = index.toLong(),
                    name = template.name,
                    templateMood = template.mood.apiValue,
                    templateUrl = context.copyResourceToCache(imageResId = template.imageResId),
                )
            }
            moodApiValues.map { mood ->
                MoodTemplatesGroupModel(
                    templateMood = mood,
                    templates = templates.filter { template -> template.templateMood == mood },
                )
            }
        }

    override suspend fun getTemplateStickerPlacements(templateId: Long): List<TemplateStickerPlacementModel> =
        withContext(context = Dispatchers.IO) {
            demoTemplates[templateId.toInt()].stickers.map { sticker ->
                TemplateStickerPlacementModel(
                    imageUrl = context.copyResourceToCache(imageResId = sticker.imageResId),
                    size = sticker.size,
                    centerX = sticker.centerX,
                    centerY = sticker.centerY,
                    rotationDegrees = sticker.rotationDegrees,
                )
            }
        }

    override suspend fun getTemplateDetailStickers(templateId: Long): List<TemplateDetailStickerModel> =
        withContext(context = Dispatchers.IO) {
            demoTemplates[templateId.toInt()].stickers.map { sticker ->
                val imageResId = sticker.imageResId
                TemplateDetailStickerModel(
                    id = demoSavedStickerId(imageResId = imageResId)
                        ?: demoCatalogStickerId(imageResId = imageResId)
                        ?: imageResId.toLong(),
                    name = context.resources.getResourceEntryName(imageResId),
                    firstStickerMood = "",
                    secondStickerMood = "",
                    stickerUrl = context.copyResourceToCache(imageResId = imageResId),
                )
            }
        }

    // 아래는 편집 화면에서 쓰지 않는다.
    override suspend fun getRecommendedTemplates(size: Int): List<HomeTemplateModel> = emptyList()

    override suspend fun getTemplateCategories(): List<TemplateCategoryModel> = emptyList()

    override suspend fun getTemplateStickers(keyword: String): List<TemplateStickerModel> = emptyList()

    override suspend fun getTodayScoopCategories(): List<TodayScoopCategoryModel> = emptyList()

    override suspend fun getMoodDiscoveryCategories(): List<MoodDiscoveryCategoryModel> = emptyList()

    override suspend fun getStickerRecommendImages(): List<Int> = emptyList()

    override suspend fun isTemplateSaved(templateId: Long): Boolean = templateId in 0L until demoTemplates.size

    override suspend fun saveArchivedTemplate(templateId: Long) = Unit

    override suspend fun removeArchivedTemplates(ids: Set<Long>) = Unit

    override suspend fun getArchivedTemplateStickers(templateId: Long): List<ArchivedTemplateStickerModel> = emptyList()
}
