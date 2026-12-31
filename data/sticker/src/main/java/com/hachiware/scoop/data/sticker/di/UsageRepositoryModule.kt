package com.hachiware.scoop.data.sticker.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.hachiware.scoop.data.sticker.datasource.DefaultUsageLocalDataSource
import com.hachiware.scoop.data.sticker.repository.DefaultUsageRepository
import com.hachiware.scoop.data.sticker.repository.UsageRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object UsageRepositoryModule {
    @Provides
    fun provideUsageRepository(
        dataStore: DataStore<Preferences>,
    ): UsageRepository = DefaultUsageRepository(
        localDataSource = DefaultUsageLocalDataSource(dataStore = dataStore),
    )
}
