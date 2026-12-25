package com.hachiware.scoop.feature.onboarding.impl.contract

internal sealed interface OnboardingEvent {
    /** 페이저의 현재 논리 페이지 인덱스가 변경되었다. */
    data class PageChanged(val pageIndex: Int) : OnboardingEvent

    /** 하단 '스쿱 시작하기' 버튼을 눌렀다. */
    data object StartClicked : OnboardingEvent
}
