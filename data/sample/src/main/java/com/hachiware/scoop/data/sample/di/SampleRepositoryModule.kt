package com.hachiware.scoop.data.sample.di

import com.hachiware.scoop.data.sample.datasource.DefaultLocalDataSource
import com.hachiware.scoop.data.sample.repository.DefaultSampleRepository
import com.hachiware.scoop.data.sample.repository.SampleRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** 본 앱과 데모 앱이 같은 샘플 저장소를 사용하도록 연결한다. */
@Module
@InstallIn(SingletonComponent::class)
internal object SampleRepositoryModule {
    @Provides
    fun provideSampleRepository(): SampleRepository = DefaultSampleRepository(DefaultLocalDataSource())
}
