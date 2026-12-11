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

/** 본 앱과 데모 앱이 같은 편집 저장소를 사용하도록 연결한다. */
@Module
@InstallIn(SingletonComponent::class)
internal object EditRepositoryModule {
    @Provides
    fun provideEditRepository(@ApplicationContext context: Context): EditRepository =
        DefaultEditRepository(
            localDataSource = DefaultEditLocalDataSource(),
            imageDataSource = DefaultEditImageDataSource(contentResolver = context.contentResolver),
        )
}
