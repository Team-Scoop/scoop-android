package com.hachiware.scoop.core.network.auth

import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthHeaderInterceptorTest {
    @Test
    fun addsBearerAuthorizationHeaderForAuthenticatedEndpoint() {
        var capturedRequest: Request? = null
        val client = createClient(
            accessToken = "sample-access-token",
            onProceed = { request -> capturedRequest = request },
        )

        client.newCall(
            request = Request.Builder()
                .url(url = "https://depromeetscoop.shop/api/v1/templates")
                .build(),
        ).execute().close()

        assertEquals(
            "Bearer sample-access-token",
            capturedRequest?.header(name = "Authorization"),
        )
    }

    @Test
    fun skipsAuthorizationHeaderForKakaoLoginEndpoint() {
        var capturedRequest: Request? = null
        val client = createClient(
            accessToken = "sample-access-token",
            onProceed = { request -> capturedRequest = request },
        )

        client.newCall(
            request = Request.Builder()
                .url(url = "https://depromeetscoop.shop/api/v1/auth/kakao")
                .build(),
        ).execute().close()

        assertNull(capturedRequest?.header(name = "Authorization"))
    }

    @Test
    fun skipsAuthorizationHeaderWhenTokenIsMissing() {
        var capturedRequest: Request? = null
        val client = createClient(
            accessToken = null,
            onProceed = { request -> capturedRequest = request },
        )

        client.newCall(
            request = Request.Builder()
                .url(url = "https://depromeetscoop.shop/api/v1/templates")
                .build(),
        ).execute().close()

        assertNull(capturedRequest?.header(name = "Authorization"))
    }

    private fun createClient(
        accessToken: String?,
        onProceed: (Request) -> Unit,
    ): OkHttpClient {
        val authHeaderInterceptor = AuthHeaderInterceptor(
            authTokenProvider = object : AuthTokenProvider {
                override suspend fun getAccessToken(): String? = accessToken
            },
        )
        return OkHttpClient.Builder()
            .addInterceptor(interceptor = authHeaderInterceptor)
            .addInterceptor { chain ->
                val request = chain.request()
                onProceed(request)
                Response.Builder()
                    .request(request = request)
                    .protocol(protocol = Protocol.HTTP_1_1)
                    .code(code = 200)
                    .message(message = "OK")
                    .body(body = "".toResponseBody(contentType = null))
                    .build()
            }
            .build()
    }
}
