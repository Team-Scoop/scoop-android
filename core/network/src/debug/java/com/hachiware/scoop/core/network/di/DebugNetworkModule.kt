package com.hachiware.scoop.core.network.di

import com.hachiware.scoop.core.network.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DebugNetworkModule {
    @Provides
    @Singleton
    fun provideRetrofit(builder: Retrofit.Builder): Retrofit {
        val baseUrl = BuildConfig.BASE_URL
        check(baseUrl.isNotBlank()) {
            "Set BASE_URL in local.properties or with -PBASE_URL before using Retrofit."
        }
        return builder.baseUrl(baseUrl).build()
    }
}
