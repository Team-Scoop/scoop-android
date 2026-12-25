package com.hachiware.scoop.data.archive.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.hachiware.scoop.data.archive.datasource.DefaultArchiveSortLocalDataSource
import com.hachiware.scoop.data.archive.repository.ArchiveSortRepository
import com.hachiware.scoop.data.archive.repository.DefaultArchiveSortRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object ArchiveSortRepositoryModule {
    @Provides
    fun provideArchiveSortRepository(
        dataStore: DataStore<Preferences>,
    ): ArchiveSortRepository = DefaultArchiveSortRepository(
        localDataSource = DefaultArchiveSortLocalDataSource(dataStore = dataStore),
    )
}
