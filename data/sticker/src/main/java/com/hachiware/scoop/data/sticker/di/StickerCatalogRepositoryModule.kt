package com.hachiware.scoop.data.sticker.di

import com.hachiware.scoop.data.sticker.remote.StickerApi
import com.hachiware.scoop.data.sticker.repository.DefaultStickerCatalogRepository
import com.hachiware.scoop.data.sticker.repository.StickerCatalogRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object StickerApiModule {
    @Provides
    @Singleton
    fun provideStickerApi(retrofit: Retrofit): StickerApi =
        retrofit.create(StickerApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class StickerCatalogRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindStickerCatalogRepository(
        impl: DefaultStickerCatalogRepository,
    ): StickerCatalogRepository
}
