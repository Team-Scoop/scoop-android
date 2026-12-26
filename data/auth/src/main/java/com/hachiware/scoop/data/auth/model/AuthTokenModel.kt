package com.hachiware.scoop.data.auth.model

import com.hachiware.scoop.data.auth.remote.KakaoLoginResponse

/** 인증 저장소가 외부에 노출하는 서비스 토큰 모델이다. */
data class AuthTokenModel(
    val accessToken: String,
    val refreshToken: String,
)

internal fun KakaoLoginResponse.toAuthTokenModel(): AuthTokenModel = AuthTokenModel(
    accessToken = accessToken,
    refreshToken = refreshToken,
)
