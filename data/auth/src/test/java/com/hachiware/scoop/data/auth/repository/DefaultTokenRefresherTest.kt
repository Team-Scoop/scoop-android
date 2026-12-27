package com.hachiware.scoop.data.auth.repository

import com.hachiware.scoop.data.auth.datasource.AuthLocalDataSource
import com.hachiware.scoop.data.auth.remote.AuthApi
import com.hachiware.scoop.data.auth.remote.KakaoLoginRequest
import com.hachiware.scoop.data.auth.remote.KakaoLoginResponse
import com.hachiware.scoop.data.auth.remote.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class DefaultTokenRefresherTest {
    private val localDataSource = FakeAuthLocalDataSource()

    @Test
    fun timeoutKeepsTokensAndIsThrown() {
        val refresher = refresher(refresh = { throw SocketTimeoutException() })

        assertThrows(SocketTimeoutException::class.java) {
            runBlocking { refresher.refreshAccessToken() }
        }
        assertEquals("old-refresh", localDataSource.storedRefreshToken)
    }

    @Test
    fun lostConnectionKeepsTokensAndIsThrown() {
        val refresher = refresher(refresh = { throw UnknownHostException() })

        assertThrows(UnknownHostException::class.java) {
            runBlocking { refresher.refreshAccessToken() }
        }
        assertEquals("old-refresh", localDataSource.storedRefreshToken)
    }

    @Test
    fun serverErrorKeepsTokensAndIsThrownAsIoException() {
        val refresher = refresher(refresh = { throw httpException(code = 503) })

        assertThrows(IOException::class.java) {
            runBlocking { refresher.refreshAccessToken() }
        }
        assertEquals("old-refresh", localDataSource.storedRefreshToken)
    }

    @Test
    fun rejectedRefreshTokenClearsTokens() {
        listOf(400, 401).forEach { code ->
            localDataSource.storedRefreshToken = "old-refresh"
            val refresher = refresher(refresh = { throw httpException(code = code) })

            assertNull(runBlocking { refresher.refreshAccessToken() })
            assertNull(localDataSource.storedRefreshToken)
        }
    }

    @Test
    fun successReplacesBothTokens() {
        val refresher = refresher(
            refresh = { KakaoLoginResponse(accessToken = "new-access", refreshToken = "new-refresh") },
        )

        assertEquals("new-access", runBlocking { refresher.refreshAccessToken() })
        assertEquals("new-refresh", localDataSource.storedRefreshToken)
    }

    private fun httpException(code: Int): HttpException = HttpException(
        Response.error<KakaoLoginResponse>(code, "".toResponseBody(contentType = null)),
    )

    private fun refresher(refresh: () -> KakaoLoginResponse): DefaultTokenRefresher = DefaultTokenRefresher(
        authApi = object : AuthApi {
            override suspend fun loginWithKakao(request: KakaoLoginRequest): KakaoLoginResponse =
                error(message = "호출하지 않는다.")

            override suspend fun refreshToken(request: RefreshTokenRequest): KakaoLoginResponse = refresh()
        },
        localDataSource = localDataSource,
    )

    private class FakeAuthLocalDataSource : AuthLocalDataSource {
        var storedAccessToken: String? = "old-access"
        var storedRefreshToken: String? = "old-refresh"

        override suspend fun getAccessToken(): String? = storedAccessToken

        override suspend fun getRefreshToken(): String? = storedRefreshToken

        override suspend fun saveTokens(accessToken: String, refreshToken: String) {
            storedAccessToken = accessToken
            storedRefreshToken = refreshToken
        }

        override suspend fun clearTokens() {
            storedAccessToken = null
            storedRefreshToken = null
        }
    }
}
