package com.hachiware.scoop.feature.onboarding.impl.contract

internal sealed interface OnboardingSideEffect {
    /** 온보딩을 마치고 로그인 화면으로 이동한다. */
    data object NavigateToLogin : OnboardingSideEffect
}
