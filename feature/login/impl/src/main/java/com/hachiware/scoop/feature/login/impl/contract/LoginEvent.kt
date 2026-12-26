package com.hachiware.scoop.feature.login.impl.contract

internal sealed interface LoginEvent {
    /** 중앙 '로그인하기' 버튼을 눌렀다. */
    data object LoginClicked : LoginEvent

    /** 사용자가 카카오계정 로그인을 취소했다. */
    data object KakaoLoginCancelled : LoginEvent

    /** 카카오계정 로그인에 실패했다. */
    data class KakaoLoginFailed(
        val message: String,
    ) : LoginEvent

    /** 서버 카카오 로그인 API 호출이 성공했다. */
    data object AuthLoginSucceeded : LoginEvent

    /** 서버 카카오 로그인 API 호출이 실패했다. */
    data class AuthLoginFailed(
        val message: String,
    ) : LoginEvent
}
