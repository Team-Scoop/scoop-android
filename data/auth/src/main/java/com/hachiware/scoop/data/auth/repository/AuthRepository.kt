package com.hachiware.scoop.data.auth.repository

import android.util.Log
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
import kotlinx.coroutines.CancellationException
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
        sessionTokenMutex.withLock {
            localDataSource.saveTokens(
                accessToken = tokenModel.accessToken,
                refreshToken = tokenModel.refreshToken,
            )
        }
        return tokenModel
    }

    override suspend fun logout() {
        sessionTokenMutex.withLock {
            // 재발급이 거절되어 이미 토큰을 지웠다면 서버에 보낼 세션이 없다.
            val token = localDataSource.getRefreshToken()
            if (!token.isNullOrBlank()) {
                logoutApi.logout(request = RefreshTokenRequest(refreshToken = token))
            }
            withContext(context = NonCancellable) {
                clearLocalSession(clearKakaoSession = ::logoutFromKakao)
            }
        }
    }

    override suspend fun withdraw() {
        // 401 시 재발급이 같은 잠금을 사용하므로 요청이 끝난 후 잠근다.
        memberApi.withdraw()
        withContext(context = NonCancellable) {
            sessionTokenMutex.withLock {
                // 서버가 이미 연결을 해제했으므로 SDK에는 로컬 토큰만 정리한다.
                clearLocalSession { TokenManagerProvider.instance.manager.clear() }
            }
        }
    }

    private suspend fun logoutFromKakao() = suspendCoroutine<Unit> { continuation ->
        // SDK가 로그아웃 결과와 무관하게 기기 토큰을 폐기한 뒤 로그인 화면으로 이동한다.
        UserApiClient.instance.logout { continuation.resume(value = Unit) }
    }

    // 서버에서 끝난 작업을 재요청하지 않도록 두 저장소의 정리 실패를 각각 처리한다.
    private suspend fun clearLocalSession(clearKakaoSession: suspend () -> Unit) {
        try {
            localDataSource.clearTokens()
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            Log.w("AuthRepository", "기기에 저장된 서비스 토큰을 삭제하지 못했다.")
        }

        try {
            clearKakaoSession()
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            Log.w("AuthRepository", "카카오 세션을 정리하지 못했다.")
        }
    }
}
