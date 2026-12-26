package com.hachiware.scoop.data.auth.repository

import com.hachiware.scoop.core.network.auth.TokenRefresher
import com.hachiware.scoop.data.auth.datasource.AuthLocalDataSource
import com.hachiware.scoop.data.auth.remote.AuthApi
import com.hachiware.scoop.data.auth.remote.RefreshTokenRequest
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

/**
 * 저장된 리프레시 토큰으로 `/api/v1/auth/refresh`를 호출하고,
 * Refresh Token Rotation 정책에 따라 새 액세스·리프레시 토큰을 모두 덮어쓴다.
 */
internal class DefaultTokenRefresher @Inject constructor(
    private val authApi: AuthApi,
    private val localDataSource: AuthLocalDataSource,
) : TokenRefresher {
    override suspend fun refreshAccessToken(): String? {
        val currentRefreshToken = localDataSource.getRefreshToken()
        if (currentRefreshToken.isNullOrBlank()) {
            return null
        }

        return try {
            val response = authApi.refreshToken(
                request = RefreshTokenRequest(refreshToken = currentRefreshToken),
            )
            localDataSource.saveTokens(
                accessToken = response.accessToken,
                refreshToken = response.refreshToken,
            )
            response.accessToken
        } catch (cancellationException: CancellationException) {
            throw cancellationException
        } catch (_: Throwable) {
            localDataSource.clearTokens()
            null
        }
    }
}
