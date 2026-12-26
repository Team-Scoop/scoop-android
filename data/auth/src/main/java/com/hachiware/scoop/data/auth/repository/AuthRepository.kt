package com.hachiware.scoop.data.auth.repository

import com.hachiware.scoop.data.auth.datasource.AuthLocalDataSource
import com.hachiware.scoop.data.auth.model.AuthTokenModel
import com.hachiware.scoop.data.auth.model.toAuthTokenModel
import com.hachiware.scoop.data.auth.remote.AuthApi
import com.hachiware.scoop.data.auth.remote.KakaoLoginRequest
import javax.inject.Inject

/** 카카오 액세스 토큰으로 서비스 로그인을 수행하고 발급된 토큰을 저장한다. */
interface AuthRepository {
    suspend fun loginWithKakao(kakaoAccessToken: String): AuthTokenModel
}

internal class DefaultAuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val localDataSource: AuthLocalDataSource,
) : AuthRepository {
    override suspend fun loginWithKakao(kakaoAccessToken: String): AuthTokenModel {
        val response = authApi.loginWithKakao(
            request = KakaoLoginRequest(kakaoAccessToken = kakaoAccessToken),
        )
        val tokenModel = response.toAuthTokenModel()
        localDataSource.saveTokens(
            accessToken = tokenModel.accessToken,
            refreshToken = tokenModel.refreshToken,
        )
        return tokenModel
    }
}
