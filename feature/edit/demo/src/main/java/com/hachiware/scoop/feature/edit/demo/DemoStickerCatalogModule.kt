package com.hachiware.scoop.feature.edit.demo

import android.content.Context
import androidx.annotation.DrawableRes
import com.hachiware.scoop.data.sticker.model.StickerItemModel
import com.hachiware.scoop.data.sticker.repository.StickerCatalogRepository
import com.hachiware.scoop.domain.sticker.model.StickerCategory
import com.hachiware.scoop.domain.sticker.model.StickerSubCategory
import com.hachiware.scoop.domain.sticker.usecase.GetStickersUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.hachiware.scoop.core.resource.R as ResourceR

/** 데모에는 로그인이 없어 스티커 API를 호출할 수 없으므로, 앱에 담긴 이미지를 카테고리별 스티커로 제공한다. */
@Module
@InstallIn(SingletonComponent::class)
internal object DemoStickerCatalogModule {
    @Provides
    fun provideGetStickersUseCase(
        @ApplicationContext context: Context,
    ): GetStickersUseCase = GetStickersUseCase(repository = DemoStickerCatalogRepository(context = context))
}

private class DemoCatalogSticker(
    val id: Long,
    val name: String,
    val category: StickerCategory,
    val subCategory: StickerSubCategory,
    @DrawableRes val imageResId: Int,
)

// 보관한 스티커에도 있는 공룡과 치와와는 같은 ID를 쓴다.
private val demoCatalogStickers = listOf(
    DemoCatalogSticker(
        id = 3L,
        name = "공룡",
        category = StickerCategory.TRENDING,
        subCategory = StickerSubCategory.TREND,
        imageResId = ResourceR.drawable.pixel_dino,
    ),
    DemoCatalogSticker(
        id = 4L,
        name = "치와와",
        category = StickerCategory.TRENDING,
        subCategory = StickerSubCategory.MEME,
        imageResId = ResourceR.drawable.animal_chihuahua,
    ),
    DemoCatalogSticker(
        id = 11L,
        name = "산타 고양이",
        category = StickerCategory.YEAR_END,
        subCategory = StickerSubCategory.CHRISTMAS,
        imageResId = ResourceR.drawable.holiday_santa_kitten_gift,
    ),
    DemoCatalogSticker(
        id = 12L,
        name = "고양이 오너먼트",
        category = StickerCategory.YEAR_END,
        subCategory = StickerSubCategory.TREE,
        imageResId = ResourceR.drawable.holiday_cat_ornament,
    ),
    DemoCatalogSticker(
        id = 13L,
        name = "여행 경비",
        category = StickerCategory.ACTIVITY,
        subCategory = StickerSubCategory.TRAVEL,
        imageResId = ResourceR.drawable.trip_paid_myself,
    ),
    DemoCatalogSticker(
        id = 14L,
        name = "추억 사진",
        category = StickerCategory.MOMENT,
        subCategory = StickerSubCategory.DATE,
        imageResId = ResourceR.drawable.trip_photo_memories,
    ),
    DemoCatalogSticker(
        id = 15L,
        name = "맛집 후기",
        category = StickerCategory.FOOD_AND_PLAY,
        subCategory = StickerSubCategory.RESTAURANT,
        imageResId = ResourceR.drawable.trip_restaurant_review,
    ),
    DemoCatalogSticker(
        id = 16L,
        name = "미니멀",
        category = StickerCategory.AESTHETIC,
        subCategory = StickerSubCategory.MINIMAL,
        imageResId = ResourceR.drawable.minimal_2,
    ),
    DemoCatalogSticker(
        id = 17L,
        name = "말풍선",
        category = StickerCategory.TEXT,
        subCategory = StickerSubCategory.SPEECH_BUBBLE,
        imageResId = ResourceR.drawable.humor_la_eul_la_bubble,
    ),
    DemoCatalogSticker(
        id = 18L,
        name = "크롬 하트",
        category = StickerCategory.POINT,
        subCategory = StickerSubCategory.HEART,
        imageResId = ResourceR.drawable.kitsch_chrome_heart,
    ),
)

internal fun demoCatalogStickerId(@DrawableRes imageResId: Int): Long? =
    demoCatalogStickers.firstOrNull { it.imageResId == imageResId }?.id

private class DemoStickerCatalogRepository(
    private val context: Context,
) : StickerCatalogRepository {
    override suspend fun getStickers(): List<StickerItemModel> = withContext(context = Dispatchers.IO) {
        demoCatalogStickers.map { sticker ->
            StickerItemModel(
                id = sticker.id,
                name = sticker.name,
                firstStickerMood = sticker.category.apiValue,
                secondStickerMood = sticker.subCategory.apiValue,
                stickerUrl = context.copyResourceToCache(imageResId = sticker.imageResId),
            )
        }
    }
}
