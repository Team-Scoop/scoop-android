package com.hachiware.scoop.data.auth.repository

import com.hachiware.scoop.core.network.auth.TokenRefresher
import com.hachiware.scoop.data.auth.datasource.AuthLocalDataSource
import com.hachiware.scoop.data.auth.remote.AuthApi
import com.hachiware.scoop.data.auth.remote.RefreshTokenRequest
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

/**
 * 저장된 리프레시 토큰으로 `/api/v1/auth/refresh`를 호출하고,
 * Refresh Token Rotation 정책에 따라 새 액세스·리프레시 토큰을 모두 덮어쓴다.
 *
 * 서버가 리프레시 토큰을 거절했을 때만 토큰을 지운다. 연결 실패나 서버 오류는 토큰을 유지하고 [IOException]으로 던진다.
 * OkHttp의 Authenticator에서 다른 예외가 나가면 앱이 종료되므로 [IOException]으로 맞춘다.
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
        } catch (httpException: HttpException) {
            if (httpException.code() !in RejectedCodes) {
                throw IOException("토큰을 재발급하지 못했다.", httpException)
            }
            localDataSource.clearTokens()
            null
        } catch (ioException: IOException) {
            throw ioException
        } catch (exception: Exception) {
            throw IOException("토큰을 재발급하지 못했다.", exception)
        }
    }

    private companion object {
        val RejectedCodes = setOf(400, 401)
    }
}
