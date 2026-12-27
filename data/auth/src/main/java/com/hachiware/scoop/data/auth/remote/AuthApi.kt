@file:OptIn(InternalSerializationApi::class)

package com.hachiware.scoop.data.auth.remote

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST

@Serializable
internal data class KakaoLoginRequest(
    @SerialName(value = "kakaoAccessToken")
    val kakaoAccessToken: String,
)

@Serializable
internal data class RefreshTokenRequest(
    @SerialName(value = "refreshToken")
    val refreshToken: String,
)

@Serializable
internal data class KakaoLoginResponse(
    @SerialName(value = "accessToken")
    val accessToken: String,
    @SerialName(value = "refreshToken")
    val refreshToken: String,
)

internal interface AuthApi {
    @POST(value = "api/v1/auth/kakao")
    suspend fun loginWithKakao(
        @Body request: KakaoLoginRequest,
    ): KakaoLoginResponse

    @POST(value = "api/v1/auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest,
    ): KakaoLoginResponse
}

/** 본문의 리프레시 토큰만 사용한다. 401 재발급 대상에서 제외한다. */
internal interface LogoutApi {
    @POST(value = "api/v1/auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest)
}

/** 인증 클라이언트가 Bearer 헤더를 추가한다. */
internal interface MemberApi {
    @DELETE(value = "api/v1/members/me")
    suspend fun withdraw()
}
