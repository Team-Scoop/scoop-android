package com.hachiware.scoop.data.auth.di

import com.hachiware.scoop.core.network.auth.AuthTokenProvider
import com.hachiware.scoop.core.network.auth.TokenRefresher
import com.hachiware.scoop.core.network.di.UnauthenticatedRetrofit
import com.hachiware.scoop.data.auth.datasource.AuthLocalDataSource
import com.hachiware.scoop.data.auth.datasource.DefaultAuthLocalDataSource
import com.hachiware.scoop.data.auth.remote.AuthApi
import com.hachiware.scoop.data.auth.remote.LogoutApi
import com.hachiware.scoop.data.auth.remote.MemberApi
import com.hachiware.scoop.data.auth.repository.AuthRepository
import com.hachiware.scoop.data.auth.repository.DefaultAuthRepository
import com.hachiware.scoop.data.auth.repository.DefaultTokenRefresher
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object AuthApiModule {
    @Provides
    @Singleton
    fun provideAuthApi(
        @UnauthenticatedRetrofit retrofit: Retrofit,
    ): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideLogoutApi(@UnauthenticatedRetrofit retrofit: Retrofit): LogoutApi =
        retrofit.create(LogoutApi::class.java)

    @Provides
    @Singleton
    fun provideMemberApi(retrofit: Retrofit): MemberApi = retrofit.create(MemberApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class AuthRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAuthLocalDataSource(
        impl: DefaultAuthLocalDataSource,
    ): AuthLocalDataSource

    @Binds
    @Singleton
    abstract fun bindAuthTokenProvider(
        impl: DefaultAuthLocalDataSource,
    ): AuthTokenProvider

    @Binds
    @Singleton
    abstract fun bindTokenRefresher(
        impl: DefaultTokenRefresher,
    ): TokenRefresher

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: DefaultAuthRepository,
    ): AuthRepository
}
