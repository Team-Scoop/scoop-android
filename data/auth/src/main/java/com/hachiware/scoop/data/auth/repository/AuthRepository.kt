package com.hachiware.scoop.data.auth.repository

import com.hachiware.scoop.data.auth.datasource.AuthLocalDataSource
import com.hachiware.scoop.data.auth.model.AuthTokenModel
import com.hachiware.scoop.data.auth.model.toAuthTokenModel
import com.hachiware.scoop.data.auth.remote.AuthApi
import com.hachiware.scoop.data.auth.remote.KakaoLoginRequest
import com.hachiware.scoop.data.auth.remote.LogoutApi
import com.hachiware.scoop.data.auth.remote.MemberApi
import com.hachiware.scoop.data.auth.remote.RefreshTokenRequest
import com.kakao.sdk.auth.TokenManagerProvider
import com.kakao.sdk.user.UserApiClient
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/** 재발급 응답이 세션 종료 후 토큰을 다시 저장하지 않도록 직렬화한다. */
internal val sessionTokenMutex = Mutex()

/** 카카오 로그인 및 서비스 세션 종료를 처리한다. */
interface AuthRepository {
    suspend fun loginWithKakao(kakaoAccessToken: String): AuthTokenModel
    suspend fun logout()
    suspend fun withdraw()
}

internal class DefaultAuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val logoutApi: LogoutApi,
    private val memberApi: MemberApi,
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

    override suspend fun logout() {
        sessionTokenMutex.withLock {
            val token = localDataSource.getRefreshToken()
            check(value = !token.isNullOrBlank()) { "저장된 리프레시 토큰이 없습니다." }
            logoutApi.logout(request = RefreshTokenRequest(refreshToken = token))
            withContext(context = NonCancellable) {
                localDataSource.clearTokens()
                // 카카오 SDK는 요청 결과와 관계없이 기기의 카카오 토큰을 폐기한다.
                suspendCoroutine<Unit> { continuation ->
                    UserApiClient.instance.logout { continuation.resume(value = Unit) }
                }
            }
        }
    }

    override suspend fun withdraw() {
        // 401 시 재발급이 같은 잠금을 사용하므로 요청이 끝난 후 잠근다.
        memberApi.withdraw()
        withContext(context = NonCancellable) {
            sessionTokenMutex.withLock {
                localDataSource.clearTokens()
                // 서버가 이미 연결을 해제했으므로 SDK에는 로컬 토큰만 정리한다.
                TokenManagerProvider.instance.manager.clear()
            }
        }
    }
}
