package com.hachiware.scoop.domain.auth.model

import com.hachiware.scoop.data.auth.model.AuthTokenModel

/** 로그인 후 발급되는 서비스 인증 토큰이다. */
data class AuthToken(
    val accessToken: String,
    val refreshToken: String,
)

internal fun AuthTokenModel.toAuthToken(): AuthToken = AuthToken(
    accessToken = accessToken,
    refreshToken = refreshToken,
)
