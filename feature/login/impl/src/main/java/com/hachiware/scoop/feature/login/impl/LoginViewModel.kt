package com.hachiware.scoop.feature.login.impl

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.auth.usecase.LoginWithKakaoUseCase
import com.hachiware.scoop.feature.login.impl.contract.LoginEvent
import com.hachiware.scoop.feature.login.impl.contract.LoginReducer
import com.hachiware.scoop.feature.login.impl.contract.LoginSideEffect
import com.hachiware.scoop.feature.login.impl.contract.LoginUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class LoginViewModel @Inject constructor(
    private val loginWithKakaoUseCase: LoginWithKakaoUseCase,
) : BaseViewModel<LoginUiState, LoginEvent, LoginSideEffect>(
    initialState = LoginUiState(),
    reducer = LoginReducer(),
) {
    fun onLoginClick() {
        sendEvent(event = LoginEvent.LoginClicked)
    }

    fun onKakaoTokenReceived(kakaoAccessToken: String) {
        if (BuildConfig.DEBUG) {
            Log.d(LogTag, "카카오계정 로그인 성공 (kakaoAccessToken=$kakaoAccessToken)")
        }
        viewModelScope.launch {
            try {
                val authToken = loginWithKakaoUseCase(kakaoAccessToken = kakaoAccessToken)
                if (BuildConfig.DEBUG) {
                    Log.d(
                        LogTag,
                        "서버 로그인 성공 (accessToken=${authToken.accessToken}, refreshToken=${authToken.refreshToken})",
                    )
                }
                sendEvent(event = LoginEvent.AuthLoginSucceeded)
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (throwable: Throwable) {
                if (BuildConfig.DEBUG) {
                    Log.e(LogTag, "서버 카카오 로그인 API 호출 실패", throwable)
                }
                sendEvent(
                    event = LoginEvent.AuthLoginFailed(
                        message = "로그인에 실패했습니다. 잠시 후 다시 시도해 주세요.",
                    ),
                )
            }
        }
    }

    fun onKakaoLoginCancelled() {
        if (BuildConfig.DEBUG) {
            Log.d(LogTag, "카카오계정 로그인 취소")
        }
        sendEvent(event = LoginEvent.KakaoLoginCancelled)
    }

    fun onKakaoLoginFailed(throwable: Throwable) {
        if (BuildConfig.DEBUG) {
            Log.e(LogTag, "카카오계정 로그인 실패", throwable)
        }
        sendEvent(
            event = LoginEvent.KakaoLoginFailed(
                message = "카카오 로그인에 실패했습니다. 잠시 후 다시 시도해 주세요.",
            ),
        )
    }

    private companion object {
        const val LogTag = "KakaoLogin"
    }
}
