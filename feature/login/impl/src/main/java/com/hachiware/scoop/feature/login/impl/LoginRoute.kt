package com.hachiware.scoop.feature.login.impl

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.login.api.LoginKey
import com.hachiware.scoop.feature.login.impl.contract.LoginSideEffect
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import com.kakao.sdk.user.UserApiClient
import kotlinx.coroutines.flow.Flow

/** 본 앱이 로그인 목적지를 등록한다. */
fun EntryProviderScope<NavKey>.registerLoginScreen(
    onLoginSuccess: () -> Unit = {},
) {
    entry<LoginKey> {
        val viewModel = hiltViewModel<LoginViewModel>()
        LoginRoute(
            viewModel = viewModel,
            onLoginSuccess = onLoginSuccess,
        )
    }
}

/** 로그인 화면의 ViewModel 상태를 구독하고 일회성 효과를 처리한다. */
@Composable
internal fun LoginRoute(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackSideEffect(
        sideEffect = viewModel.sideEffect,
        onKakaoTokenReceived = viewModel::onKakaoTokenReceived,
        onKakaoLoginCancelled = viewModel::onKakaoLoginCancelled,
        onKakaoLoginFailed = viewModel::onKakaoLoginFailed,
        onLoginSuccess = onLoginSuccess,
    )
    LoginScreen(
        uiState = uiState,
        onLoginClick = viewModel::onLoginClick,
    )
}

@Composable
private fun TrackSideEffect(
    sideEffect: Flow<LoginSideEffect>,
    onKakaoTokenReceived: (String) -> Unit,
    onKakaoLoginCancelled: () -> Unit,
    onKakaoLoginFailed: (Throwable) -> Unit,
    onLoginSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val currentOnKakaoTokenReceived by rememberUpdatedState(newValue = onKakaoTokenReceived)
    val currentOnKakaoLoginCancelled by rememberUpdatedState(newValue = onKakaoLoginCancelled)
    val currentOnKakaoLoginFailed by rememberUpdatedState(newValue = onKakaoLoginFailed)
    val currentOnLoginSuccess by rememberUpdatedState(newValue = onLoginSuccess)

    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                LoginSideEffect.RequestKakaoAccountLogin -> {
                    UserApiClient.instance.loginWithKakaoAccount(context = context) { token, error ->
                        when {
                            error != null -> {
                                if (error is ClientError && error.reason == ClientErrorCause.Cancelled) {
                                    currentOnKakaoLoginCancelled()
                                } else {
                                    currentOnKakaoLoginFailed(error)
                                }
                            }

                            token != null -> {
                                currentOnKakaoTokenReceived(token.accessToken)
                            }

                            else -> {
                                currentOnKakaoLoginFailed(
                                    IllegalStateException("카카오 토큰을 받지 못했습니다."),
                                )
                            }
                        }
                    }
                }

                LoginSideEffect.NavigateToHome -> currentOnLoginSuccess()

                is LoginSideEffect.ShowError -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
