package com.hachiware.scoop.data.sticker.di

import android.content.Context
import com.hachiware.scoop.data.sticker.datasource.DefaultSavedStickerLocalDataSource
import com.hachiware.scoop.data.sticker.repository.DefaultSavedStickerRepository
import com.hachiware.scoop.data.sticker.repository.SavedStickerRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object SavedStickerRepositoryModule {
    @Provides
    fun provideSavedStickerRepository(
        @ApplicationContext context: Context,
    ): SavedStickerRepository = DefaultSavedStickerRepository(
        localDataSource = DefaultSavedStickerLocalDataSource(packageName = context.packageName),
    )
}
