package com.hachiware.scoop.data.template.di

import android.content.Context
import com.hachiware.scoop.data.template.datasource.DefaultArchiveLocalDataSource
import com.hachiware.scoop.data.template.datasource.DefaultMoodDiscoveryLocalDataSource
import com.hachiware.scoop.data.template.datasource.DefaultStickerRecommendLocalDataSource
import com.hachiware.scoop.data.template.datasource.DefaultTemplateLocalDataSource
import com.hachiware.scoop.data.template.datasource.DefaultTodayScoopLocalDataSource
import com.hachiware.scoop.data.template.remote.InventoryTemplateApi
import com.hachiware.scoop.data.template.remote.TemplateApi
import com.hachiware.scoop.data.template.repository.DefaultTemplateRepository
import com.hachiware.scoop.data.template.repository.TemplateRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

/** 모든 피처가 공용 템플릿 저장소를 주입받도록 연결한다. */
@Module
@InstallIn(SingletonComponent::class)
internal object TemplateRepositoryModule {
    @Provides
    @Singleton
    fun provideTemplateApi(retrofit: Retrofit): TemplateApi =
        retrofit.create(TemplateApi::class.java)

    @Provides
    @Singleton
    fun provideInventoryTemplateApi(retrofit: Retrofit): InventoryTemplateApi =
        retrofit.create(InventoryTemplateApi::class.java)

    @Provides
    @Singleton
    fun provideTemplateRepository(
        @ApplicationContext context: Context,
        templateApi: TemplateApi,
    ): TemplateRepository =
        DefaultTemplateRepository(
            templateApi = templateApi,
            localDataSource = DefaultTemplateLocalDataSource(),
            todayScoopLocalDataSource = DefaultTodayScoopLocalDataSource(),
            moodDiscoveryLocalDataSource = DefaultMoodDiscoveryLocalDataSource(),
            stickerRecommendLocalDataSource = DefaultStickerRecommendLocalDataSource(),
            archiveLocalDataSource = DefaultArchiveLocalDataSource(packageName = context.packageName),
        )
}
