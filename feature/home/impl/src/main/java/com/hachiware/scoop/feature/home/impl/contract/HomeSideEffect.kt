package com.hachiware.scoop.feature.home.impl.contract

/** 홈 화면의 단발성 부수 효과. */
internal sealed interface HomeSideEffect {
    data object NavigateToMyPage : HomeSideEffect
}
