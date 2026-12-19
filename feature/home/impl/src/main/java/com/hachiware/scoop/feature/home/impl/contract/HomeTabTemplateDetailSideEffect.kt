package com.hachiware.scoop.feature.home.impl.contract

/** 홈 탭 템플릿 상세 화면의 단발성 부수 효과. */
internal sealed interface HomeTabTemplateDetailSideEffect {
    data class ShowSaveSnackbar(val message: String) : HomeTabTemplateDetailSideEffect
}
