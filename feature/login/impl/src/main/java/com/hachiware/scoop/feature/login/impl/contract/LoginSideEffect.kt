package com.hachiware.scoop.feature.login.impl.contract

internal sealed interface LoginSideEffect {
    /** 카카오계정 로그인 플로우를 시작한다. */
    data object RequestKakaoAccountLogin : LoginSideEffect

    /** 로그인 성공 후 홈 화면으로 이동한다. */
    data object NavigateToHome : LoginSideEffect

    /** 로그인 실패 메시지를 사용자에게 알린다. */
    data class ShowError(
        val message: String,
    ) : LoginSideEffect
}
