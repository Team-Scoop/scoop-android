package com.hachiware.scoop.feature.edit.demo

import android.content.Context
import android.net.Uri
import androidx.annotation.DrawableRes
import com.hachiware.scoop.data.sticker.model.SavedStickerModel
import com.hachiware.scoop.data.sticker.repository.SavedStickerRepository
import com.hachiware.scoop.domain.sticker.usecase.GetSavedStickersUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import com.hachiware.scoop.core.resource.R as ResourceR

/** 데모에는 로그인이 없어 보관함 API를 호출할 수 없으므로, 앱에 담긴 이미지를 보관한 스티커로 제공한다. */
@Module
@InstallIn(SingletonComponent::class)
internal object DemoSavedStickerModule {
    @Provides
    fun provideGetSavedStickersUseCase(
        @ApplicationContext context: Context,
    ): GetSavedStickersUseCase =
        GetSavedStickersUseCase(repository = DemoSavedStickerRepository(context = context))
}

private val demoStickerImages = listOf(
    "하트" to ResourceR.drawable.chrome_heart,
    "체리" to ResourceR.drawable.chrome_cherries,
    "클립" to ResourceR.drawable.chrome_binder_clip,
    "공룡" to ResourceR.drawable.pixel_dino,
    "치와와" to ResourceR.drawable.animal_chihuahua,
)

internal fun demoSavedStickerId(@DrawableRes imageResId: Int): Long? =
    demoStickerImages.indexOfFirst { it.second == imageResId }.takeIf { it >= 0 }?.toLong()

private class DemoSavedStickerRepository(
    private val context: Context,
) : SavedStickerRepository {
    override suspend fun getSavedStickers(oldestFirst: Boolean): List<SavedStickerModel> =
        withContext(context = Dispatchers.IO) {
            val stickers = demoStickerImages.mapIndexed { index, (name, imageResId) ->
                SavedStickerModel(
                    id = index.toLong(),
                    name = name,
                    firstMood = "",
                    secondMood = "",
                    imageUrl = context.copyResourceToCache(imageResId = imageResId),
                )
            }
            if (oldestFirst) stickers.asReversed() else stickers
        }

    override suspend fun isStickerSaved(stickerId: Long): Boolean =
        stickerId in 0L until demoStickerImages.size

    override suspend fun saveSticker(stickerId: Long) = Unit

    override suspend fun removeSavedStickers(ids: Set<Long>) = Unit
}

/** 실제 응답처럼 URL로 읽을 수 있도록 리소스를 파일로 복사한다. */
internal fun Context.copyResourceToCache(@DrawableRes imageResId: Int): String {
    val file = File(cacheDir, "demo_image_$imageResId")
    resources.openRawResource(imageResId).use { input ->
        file.outputStream().use { output -> input.copyTo(out = output) }
    }
    return Uri.fromFile(file).toString()
}
