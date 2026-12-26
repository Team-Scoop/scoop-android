package com.hachiware.scoop.core.network.auth

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/** 저장된 서비스 액세스 토큰을 `Authorization: Bearer ...` 헤더로 자동 첨부한다. */
internal class AuthHeaderInterceptor @Inject constructor(
    private val authTokenProvider: AuthTokenProvider,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        if (shouldSkipAuthHeader(path = originalRequest.url.encodedPath) ||
            originalRequest.header(name = AuthorizationHeader) != null
        ) {
            return chain.proceed(request = originalRequest)
        }

        val accessToken = runBlocking { authTokenProvider.getAccessToken() }
        if (accessToken.isNullOrBlank()) {
            return chain.proceed(request = originalRequest)
        }

        val authenticatedRequest = originalRequest.newBuilder()
            .header(name = AuthorizationHeader, value = "$BearerPrefix$accessToken")
            .build()
        return chain.proceed(request = authenticatedRequest)
    }

    private fun shouldSkipAuthHeader(path: String): Boolean =
        UnauthenticatedPaths.any { excludedPath -> path.endsWith(suffix = excludedPath) }

    private companion object {
        const val AuthorizationHeader = "Authorization"
        const val BearerPrefix = "Bearer "
        val UnauthenticatedPaths = setOf(
            "/api/v1/auth/kakao",
            "/api/v1/auth/refresh",
        )
    }
}
