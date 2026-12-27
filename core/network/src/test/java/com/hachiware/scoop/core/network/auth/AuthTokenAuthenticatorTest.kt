package com.hachiware.scoop.core.network.auth

import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.net.SocketTimeoutException

class AuthTokenAuthenticatorTest {
    @Test
    fun refreshesTokenAndRetriesWithNewBearerHeaderOn401() {
        var refreshCallCount = 0
        val authenticator = AuthTokenAuthenticator(
            authTokenProvider = object : AuthTokenProvider {
                override suspend fun getAccessToken(): String = "expired-token"
            },
            tokenRefresher = object : TokenRefresher {
                override suspend fun refreshAccessToken(): String {
                    refreshCallCount++
                    return "fresh-access-token"
                }
            },
        )
        val response = createUnauthorizedResponse(
            url = "https://depromeetscoop.shop/api/v1/templates",
            authorizationHeader = "Bearer expired-token",
        )

        val retriedRequest = authenticator.authenticate(route = null, response = response)

        assertEquals(1, refreshCallCount)
        assertEquals("Bearer fresh-access-token", retriedRequest?.header(name = "Authorization"))
    }

    @Test
    fun reusesAlreadyRotatedTokenWithoutCallingRefreshAgain() {
        var refreshCallCount = 0
        val authenticator = AuthTokenAuthenticator(
            authTokenProvider = object : AuthTokenProvider {
                override suspend fun getAccessToken(): String = "already-rotated-token"
            },
            tokenRefresher = object : TokenRefresher {
                override suspend fun refreshAccessToken(): String {
                    refreshCallCount++
                    return "should-not-be-called"
                }
            },
        )
        val response = createUnauthorizedResponse(
            url = "https://depromeetscoop.shop/api/v1/templates",
            authorizationHeader = "Bearer expired-token",
        )

        val retriedRequest = authenticator.authenticate(route = null, response = response)

        assertEquals(0, refreshCallCount)
        assertEquals("Bearer already-rotated-token", retriedRequest?.header(name = "Authorization"))
    }

    @Test
    fun returnsNullWhenRefreshFails() {
        val authenticator = AuthTokenAuthenticator(
            authTokenProvider = object : AuthTokenProvider {
                override suspend fun getAccessToken(): String = "expired-token"
            },
            tokenRefresher = object : TokenRefresher {
                override suspend fun refreshAccessToken(): String? = null
            },
        )
        val response = createUnauthorizedResponse(
            url = "https://depromeetscoop.shop/api/v1/templates",
            authorizationHeader = "Bearer expired-token",
        )

        val retriedRequest = authenticator.authenticate(route = null, response = response)

        assertNull(retriedRequest)
    }

    @Test
    fun propagatesTimeoutFromRefresh() {
        val authenticator = AuthTokenAuthenticator(
            authTokenProvider = object : AuthTokenProvider {
                override suspend fun getAccessToken(): String = "expired-token"
            },
            tokenRefresher = object : TokenRefresher {
                override suspend fun refreshAccessToken(): String = throw SocketTimeoutException()
            },
        )
        val response = createUnauthorizedResponse(
            url = "https://depromeetscoop.shop/api/v1/templates",
            authorizationHeader = "Bearer expired-token",
        )

        assertThrows(SocketTimeoutException::class.java) {
            authenticator.authenticate(route = null, response = response)
        }
    }

    @Test
    fun returnsNullForUnauthenticatedRefreshEndpoint() {
        var refreshCallCount = 0
        val authenticator = AuthTokenAuthenticator(
            authTokenProvider = object : AuthTokenProvider {
                override suspend fun getAccessToken(): String = "expired-token"
            },
            tokenRefresher = object : TokenRefresher {
                override suspend fun refreshAccessToken(): String {
                    refreshCallCount++
                    return "fresh-access-token"
                }
            },
        )
        val response = createUnauthorizedResponse(
            url = "https://depromeetscoop.shop/api/v1/auth/refresh",
            authorizationHeader = null,
        )

        val retriedRequest = authenticator.authenticate(route = null, response = response)

        assertEquals(0, refreshCallCount)
        assertNull(retriedRequest)
    }

    @Test
    fun returnsNullWhenRetryLimitIsReached() {
        var refreshCallCount = 0
        val authenticator = AuthTokenAuthenticator(
            authTokenProvider = object : AuthTokenProvider {
                override suspend fun getAccessToken(): String = "expired-token"
            },
            tokenRefresher = object : TokenRefresher {
                override suspend fun refreshAccessToken(): String {
                    refreshCallCount++
                    return "fresh-access-token"
                }
            },
        )
        val firstUnauthorized = createUnauthorizedResponse(
            url = "https://depromeetscoop.shop/api/v1/templates",
            authorizationHeader = "Bearer expired-token",
        )
        val secondUnauthorized = createUnauthorizedResponse(
            url = "https://depromeetscoop.shop/api/v1/templates",
            authorizationHeader = "Bearer fresh-access-token",
            priorResponse = firstUnauthorized,
        )

        val retriedRequest = authenticator.authenticate(route = null, response = secondUnauthorized)

        assertEquals(0, refreshCallCount)
        assertNull(retriedRequest)
    }

    private fun createUnauthorizedResponse(
        url: String,
        authorizationHeader: String?,
        priorResponse: Response? = null,
    ): Response {
        val requestBuilder = Request.Builder().url(url = url)
        if (authorizationHeader != null) {
            requestBuilder.header(name = "Authorization", value = authorizationHeader)
        }
        val responseBuilder = Response.Builder()
            .request(request = requestBuilder.build())
            .protocol(protocol = Protocol.HTTP_1_1)
            .code(code = 401)
            .message(message = "Unauthorized")
            .body(body = "".toResponseBody(contentType = null))
        if (priorResponse != null) {
            responseBuilder.priorResponse(priorResponse = priorResponse)
        }
        return responseBuilder.build()
    }
}
