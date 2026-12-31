package com.hachiware.scoop.feature.archive.demo

import android.content.Context
import androidx.annotation.DrawableRes
import com.hachiware.scoop.data.sticker.model.SavedStickerModel
import com.hachiware.scoop.data.sticker.repository.SavedStickerRepository
import com.hachiware.scoop.data.template.model.ArchivedTemplateModel
import com.hachiware.scoop.data.template.model.ArchivedTemplateStickerModel
import com.hachiware.scoop.data.template.repository.TemplateRepository
import com.hachiware.scoop.domain.sticker.usecase.GetSavedStickersUseCase
import com.hachiware.scoop.domain.sticker.usecase.RemoveSavedStickersUseCase
import com.hachiware.scoop.domain.template.usecase.GetArchivedTemplateStickersUseCase
import com.hachiware.scoop.domain.template.usecase.GetArchivedTemplatesUseCase
import com.hachiware.scoop.domain.template.usecase.RemoveArchivedTemplatesUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import com.hachiware.scoop.core.resource.R as ResourceR

/**
 * 데모에는 로그인이 없어 보관함 API를 호출할 수 없으므로, 앱에 담긴 이미지를 보관한 항목으로 제공한다.
 *
 * 사용 횟수는 본 앱처럼 기기에 저장되므로, 스티커를 복사하거나 사진에 쓰면 '자주 쓴 순'에 반영된다.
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
}

private class DemoSticker(val id: Long, val name: String, @DrawableRes val imageResId: Int)

private class DemoTemplate(val id: Long, val name: String, val mood: String, val stickerIds: Set<Long>)

// 최근에 보관한 순서다.
private val demoStickers = listOf(
    DemoSticker(id = 5L, name = "하트", imageResId = ResourceR.drawable.chrome_heart),
    DemoSticker(id = 4L, name = "체리", imageResId = ResourceR.drawable.chrome_cherries),
    DemoSticker(id = 3L, name = "클립", imageResId = ResourceR.drawable.chrome_binder_clip),
    DemoSticker(id = 2L, name = "공룡", imageResId = ResourceR.drawable.pixel_dino),
    DemoSticker(id = 1L, name = "치와와", imageResId = ResourceR.drawable.animal_chihuahua),
)

private val demoTemplates = listOf(
    DemoTemplate(id = 2L, name = "크롬", mood = "KITSCH", stickerIds = setOf(5L, 4L, 3L)),
    DemoTemplate(id = 1L, name = "동물", mood = "HUMOR", stickerIds = setOf(1L, 2L)),
)

@Singleton
internal class DemoSavedStickerRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    repository: SavedStickerRepository,
) : SavedStickerRepository by repository {
    private var stickers = demoStickers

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
    private var templates = demoTemplates

    override suspend fun getArchivedTemplates(oldestFirst: Boolean): List<ArchivedTemplateModel> =
        (if (oldestFirst) templates.asReversed() else templates).map { template ->
            ArchivedTemplateModel(
                id = template.id,
                name = template.name,
                mood = template.mood,
                imageUrl = context.resourceUri(imageResId = template.stickers.first().imageResId),
            )
        }

    override suspend fun getArchivedTemplateStickers(templateId: Long): List<ArchivedTemplateStickerModel> =
        demoTemplates.first { template -> template.id == templateId }.stickers.map { sticker ->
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

    private val DemoTemplate.stickers: List<DemoSticker>
        get() = demoStickers.filter { sticker -> sticker.id in stickerIds }
}

/** 보관함이 편집기에 리소스로 넘길 수 있는 형식의 주소. */
private fun Context.resourceUri(@DrawableRes imageResId: Int): String = "android.resource://$packageName/$imageResId"
