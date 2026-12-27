package com.hachiware.scoop.data.auth.repository

import com.hachiware.scoop.core.common.network.NonRetryableIOException
import com.hachiware.scoop.core.network.auth.TokenRefresher
import com.hachiware.scoop.data.auth.datasource.AuthLocalDataSource
import com.hachiware.scoop.data.auth.remote.AuthApi
import com.hachiware.scoop.data.auth.remote.RefreshTokenRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import java.io.IOException
import java.net.HttpURLConnection.HTTP_BAD_REQUEST
import java.net.HttpURLConnection.HTTP_CLIENT_TIMEOUT
import java.net.HttpURLConnection.HTTP_UNAUTHORIZED
import javax.inject.Inject

/**
 * 저장된 리프레시 토큰으로 `/api/v1/auth/refresh`를 호출하고,
 * Refresh Token Rotation 정책에 따라 새 액세스·리프레시 토큰을 모두 덮어쓴다.
 *
 * 재발급 요청 오류(400)와 토큰 무효(401) 모두 원래 요청의 재시도를 중단하되, 401일 때만 토큰을 지운다.
 * 연결 실패와 일시적인 HTTP 오류는 재시도할 수 있도록 [IOException]으로 전달한다.
 * 응답 해석이나 저장에 실패하면 이미 사용한 리프레시 토큰으로 재발급을 반복하지 않는다.
 */
internal class DefaultTokenRefresher @Inject constructor(
    private val authApi: AuthApi,
    private val localDataSource: AuthLocalDataSource,
) : TokenRefresher {
    override suspend fun refreshAccessToken(): String? = sessionTokenMutex.withLock {
        refreshStoredToken()
    }

    private suspend fun refreshStoredToken(): String? {
        val currentRefreshToken = accessTokenStore { localDataSource.getRefreshToken() }
        if (currentRefreshToken.isNullOrBlank()) {
            return null
        }

        val response = try {
            authApi.refreshToken(
                request = RefreshTokenRequest(refreshToken = currentRefreshToken),
            )
        } catch (cancellationException: CancellationException) {
            throw cancellationException
        } catch (httpException: HttpException) {
            when (httpException.code()) {
                HTTP_BAD_REQUEST -> return null
                HTTP_UNAUTHORIZED -> {
                    accessTokenStore { localDataSource.clearTokens() }
                    return null
                }
                HTTP_CLIENT_TIMEOUT, 429, in 500..599 -> throw IOException("토큰을 재발급하지 못했다.", httpException)
                else -> throw NonRetryableIOException(message = "토큰 재발급 요청이 거절됐다.", cause = httpException)
            }
        } catch (ioException: IOException) {
            throw ioException
        } catch (exception: Exception) {
            throw NonRetryableIOException(message = "토큰 재발급 응답을 처리하지 못했다.", cause = exception)
        }
        accessTokenStore {
            localDataSource.saveTokens(
                accessToken = response.accessToken,
                refreshToken = response.refreshToken,
            )
        }
        return response.accessToken
    }

    private suspend fun <T> accessTokenStore(block: suspend () -> T): T =
        try {
            block()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            throw NonRetryableIOException(message = "기기에 저장한 토큰을 처리하지 못했다.", cause = exception)
        }
}
