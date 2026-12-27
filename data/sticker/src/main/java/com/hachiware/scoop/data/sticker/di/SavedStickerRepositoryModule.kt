package com.hachiware.scoop.data.sticker.di

import com.hachiware.scoop.data.sticker.remote.InventoryStickerApi
import com.hachiware.scoop.data.sticker.repository.DefaultSavedStickerRepository
import com.hachiware.scoop.data.sticker.repository.SavedStickerRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object SavedStickerRepositoryModule {
    @Provides
    @Singleton
    fun provideInventoryStickerApi(retrofit: Retrofit): InventoryStickerApi =
        retrofit.create(InventoryStickerApi::class.java)

    @Provides
    fun provideSavedStickerRepository(
        inventoryStickerApi: InventoryStickerApi,
    ): SavedStickerRepository = DefaultSavedStickerRepository(inventoryStickerApi = inventoryStickerApi)
}
