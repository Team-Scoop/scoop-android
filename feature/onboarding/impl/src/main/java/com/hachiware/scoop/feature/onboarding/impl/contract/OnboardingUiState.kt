package com.hachiware.scoop.feature.onboarding.impl.contract

import androidx.annotation.RawRes
import androidx.compose.runtime.Immutable
import com.hachiware.scoop.core.resource.R as ResourceR

/**
 * 온보딩 페이저의 개별 페이지 정보와 자동 전환 재생 시간을 정의한다.
 *
 * @property title 상단 대표 안내 문구.
 * @property subtitle 상단 보조 설명 문구.
 * @property lottieResId 페이지 중앙에 재생할 Lottie raw 리소스 ID.
 * @property durationMillis 다음 페이지로 자동 전환되기까지 대기할 재생 시간(ms).
 */
@Immutable
internal data class OnboardingPage(
    val title: String,
    val subtitle: String,
    @param:RawRes val lottieResId: Int,
    val durationMillis: Long,
)

internal val DefaultOnboardingPages: List<OnboardingPage> = listOf(
    OnboardingPage(
        title = "어떻게 꾸며야 할지 모르겠을 때?",
        subtitle = "다양한 템플릿과 스티커로 사진을 꾸며요",
        lottieResId = ResourceR.raw.lottie_scoop_onboarding_1,
        durationMillis = 4_500L,
    ),
    OnboardingPage(
        title = "내 취향인 스티커로 사꾸하기",
        subtitle = "간단한 편집으로 사진 꾸미기를 할 수 있어요",
        lottieResId = ResourceR.raw.lottie_scoop_onboarding_2,
        durationMillis = 5_500L,
    ),
    OnboardingPage(
        title = "좋아하는 것들로 내 스티커 완성!",
        subtitle = "직접 찍은 사진으로 나만의 스티커를 만들어요",
        lottieResId = ResourceR.raw.lottie_scoop_onboarding_3,
        durationMillis = 6_500L,
    ),
)

@Immutable
internal data class OnboardingUiState(
    val pages: List<OnboardingPage> = DefaultOnboardingPages,
    val currentPageIndex: Int = 0,
) {
    val currentPage: OnboardingPage
        get() = pages[currentPageIndex.coerceIn(minimumValue = 0, maximumValue = pages.lastIndex)]
}
