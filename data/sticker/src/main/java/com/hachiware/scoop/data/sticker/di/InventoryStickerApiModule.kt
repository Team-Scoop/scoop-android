package com.hachiware.scoop.data.sticker.di

import com.hachiware.scoop.data.sticker.remote.InventoryStickerApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object InventoryStickerApiModule {
    @Provides
    @Singleton
    fun provideInventoryStickerApi(retrofit: Retrofit): InventoryStickerApi =
        retrofit.create(InventoryStickerApi::class.java)
}
