package com.hachiware.scoop.core.network.di

import com.hachiware.scoop.core.network.BuildConfig
import com.hachiware.scoop.core.network.auth.AuthHeaderInterceptor
import com.hachiware.scoop.core.network.auth.AuthTokenAuthenticator
import com.hachiware.scoop.core.network.auth.AuthTokenProvider
import com.hachiware.scoop.core.network.auth.TokenRefresher
import dagger.BindsOptionalOf
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.Optional
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class OptionalAuthBindingsModule {
    @BindsOptionalOf
    abstract fun bindOptionalAuthTokenProvider(): AuthTokenProvider

    @BindsOptionalOf
    abstract fun bindOptionalTokenRefresher(): TokenRefresher
}

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(
        authTokenProvider: Optional<AuthTokenProvider>,
        tokenRefresher: Optional<TokenRefresher>,
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
        if (authTokenProvider.isPresent) {
            val provider = authTokenProvider.get()
            builder.addInterceptor(
                interceptor = AuthHeaderInterceptor(authTokenProvider = provider),
            )
            if (tokenRefresher.isPresent) {
                builder.authenticator(
                    authenticator = AuthTokenAuthenticator(
                        authTokenProvider = provider,
                        tokenRefresher = tokenRefresher.get(),
                    ),
                )
            }
        }
        if (BuildConfig.DEBUG) {
            builder.addInterceptor(interceptor = createLoggingInterceptor())
        }
        return builder.build()
    }

    @Provides
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit =
        createRetrofit(client = client, json = json)

    @Provides
    @Singleton
    @UnauthenticatedRetrofit
    fun provideUnauthenticatedRetrofit(json: Json): Retrofit {
        val builder = OkHttpClient.Builder()
        if (BuildConfig.DEBUG) {
            // 인증 요청 본문과 응답에는 토큰이 포함된다.
            builder.addInterceptor(
                interceptor = HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                },
            )
        }
        return createRetrofit(client = builder.build(), json = json)
    }

    private fun createLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            redactHeader(name = "Authorization")
            level = HttpLoggingInterceptor.Level.BODY
        }

    private fun createRetrofit(client: OkHttpClient, json: Json): Retrofit {
        val normalizedBaseUrl = if (BuildConfig.BASEURL.endsWith(suffix = "/")) {
            BuildConfig.BASEURL
        } else {
            "${BuildConfig.BASEURL}/"
        }
        return Retrofit.Builder()
            .baseUrl(normalizedBaseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory(contentType = "application/json".toMediaType()))
            .build()
    }
}
