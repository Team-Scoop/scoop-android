package com.hachiware.scoop.data.auth.repository

import com.hachiware.scoop.core.common.network.NonRetryableIOException
import com.hachiware.scoop.data.auth.datasource.AuthLocalDataSource
import com.hachiware.scoop.data.auth.remote.AuthApi
import com.hachiware.scoop.data.auth.remote.KakaoLoginRequest
import com.hachiware.scoop.data.auth.remote.KakaoLoginResponse
import com.hachiware.scoop.data.auth.remote.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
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
    fun transientHttpErrorsRemainRetryable() {
        listOf(408, 429, 503).forEach { code ->
            val refresher = refresher(refresh = { throw httpException(code = code) })

            val error = assertThrows(IOException::class.java) {
                runBlocking { refresher.refreshAccessToken() }
            }
            assertFalse(error is NonRetryableIOException)
            assertEquals("old-refresh", localDataSource.storedRefreshToken)
        }
    }

    @Test
    fun permanentRequestAndResponseErrorsKeepTokensAndStopRetries() {
        val failures = listOf(httpException(code = 403), httpException(code = 404), SerializationException(message = "bad JSON"))
        failures.forEach { cause ->
            val refresher = refresher(refresh = { throw cause })

            val error = assertThrows(NonRetryableIOException::class.java) {
                runBlocking { refresher.refreshAccessToken() }
            }
            assertSame(cause, error.cause)
            assertEquals("old-access", localDataSource.storedAccessToken)
            assertEquals("old-refresh", localDataSource.storedRefreshToken)
        }
    }

    @Test
    fun failedTokenSaveDoesNotRetryRefresh() {
        localDataSource.saveError = IOException("disk full")
        val refresher = refresher {
            KakaoLoginResponse(accessToken = "new-access", refreshToken = "new-refresh")
        }

        val error = assertThrows(NonRetryableIOException::class.java) {
            runBlocking { refresher.refreshAccessToken() }
        }
        assertSame(localDataSource.saveError, error.cause)
    }

    @Test
    fun badRequestStopsRetryAndKeepsBothTokens() {
        val refresher = refresher(refresh = { throw httpException(code = 400) })

        assertNull(runBlocking { refresher.refreshAccessToken() })
        assertEquals("old-access", localDataSource.storedAccessToken)
        assertEquals("old-refresh", localDataSource.storedRefreshToken)
    }

    @Test
    fun unauthorizedStopsRetryAndClearsBothTokens() {
        val refresher = refresher(refresh = { throw httpException(code = 401) })

        assertNull(runBlocking { refresher.refreshAccessToken() })
        assertNull(localDataSource.storedAccessToken)
        assertNull(localDataSource.storedRefreshToken)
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
        var saveError: IOException? = null

        override suspend fun getAccessToken(): String? = storedAccessToken

        override suspend fun getRefreshToken(): String? = storedRefreshToken

        override suspend fun saveTokens(accessToken: String, refreshToken: String) {
            saveError?.let { throw it }
            storedAccessToken = accessToken
            storedRefreshToken = refreshToken
        }

        override suspend fun clearTokens() {
            storedAccessToken = null
            storedRefreshToken = null
        }
    }
}
