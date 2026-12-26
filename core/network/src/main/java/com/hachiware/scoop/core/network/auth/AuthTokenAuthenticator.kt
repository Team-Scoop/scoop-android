package com.hachiware.scoop.core.network.auth

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 401 응답 시 저장된 리프레시 토큰으로 토큰을 재발급하고 원래 요청을 재시도한다.
 * 동시 401 요청 시 [refreshMutex]로 중복 재발급을 방지해 Refresh Token Rotation을 안전하게 처리한다.
 */
@Singleton
internal class AuthTokenAuthenticator @Inject constructor(
    private val authTokenProvider: AuthTokenProvider,
    private val tokenRefresher: TokenRefresher,
) : Authenticator {
    private val refreshMutex = Mutex()

    override fun authenticate(route: Route?, response: Response): Request? {
        val originalRequest = response.request
        if (shouldSkipRefresh(path = originalRequest.url.encodedPath)) {
            return null
        }
        if (responseCount(response = response) >= MaxRetryCount) {
            return null
        }

        val failedAccessToken = originalRequest.header(name = AuthorizationHeader)
            ?.removePrefix(prefix = BearerPrefix)

        val newAccessToken = runBlocking {
            refreshMutex.withLock {
                val latestAccessToken = authTokenProvider.getAccessToken()
                if (!latestAccessToken.isNullOrBlank() && latestAccessToken != failedAccessToken) {
                    return@withLock latestAccessToken
                }
                tokenRefresher.refreshAccessToken()
            }
        } ?: return null

        return originalRequest.newBuilder()
            .header(name = AuthorizationHeader, value = "$BearerPrefix$newAccessToken")
            .build()
    }

    private fun shouldSkipRefresh(path: String): Boolean =
        UnauthenticatedPaths.any { excludedPath -> path.endsWith(suffix = excludedPath) }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    private companion object {
        const val AuthorizationHeader = "Authorization"
        const val BearerPrefix = "Bearer "
        const val MaxRetryCount = 2
        val UnauthenticatedPaths = setOf(
            "/api/v1/auth/kakao",
            "/api/v1/auth/refresh",
        )
    }
}
