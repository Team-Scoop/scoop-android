package com.hachiware.scoop.data.edit.di

import android.content.Context
import com.hachiware.scoop.data.edit.datasource.DefaultEditImageDataSource
import com.hachiware.scoop.data.edit.datasource.DefaultEditLocalDataSource
import com.hachiware.scoop.data.edit.repository.DefaultEditRepository
import com.hachiware.scoop.data.edit.repository.EditRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object EditRepositoryModule {
    @Provides
    fun provideEditRepository(@ApplicationContext context: Context): EditRepository =
        DefaultEditRepository(
            localDataSource = DefaultEditLocalDataSource(),
            imageDataSource = DefaultEditImageDataSource(context = context),
        )
}
