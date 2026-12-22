package com.hachiware.scoop.data.sticker.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.hachiware.scoop.data.sticker.datasource.DefaultMyStickerLocalDataSource
import com.hachiware.scoop.data.sticker.repository.DefaultMyStickerRepository
import com.hachiware.scoop.data.sticker.repository.MyStickerRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object MyStickerRepositoryModule {
    @Provides
    fun provideMyStickerRepository(
        @ApplicationContext context: Context,
        dataStore: DataStore<Preferences>,
    ): MyStickerRepository = DefaultMyStickerRepository(
        localDataSource = DefaultMyStickerLocalDataSource(context = context, dataStore = dataStore),
    )
}
