package com.hachiware.scoop.core.network.auth

/** API 요청 헤더에 첨부할 서비스 액세스 토큰을 제공한다. */
interface AuthTokenProvider {
    suspend fun getAccessToken(): String?
}
