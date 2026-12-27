package com.hachiware.scoop.feature.home.impl.contract

/** 홈 탭 템플릿 상세 화면의 단발성 부수 효과. */
internal sealed interface HomeTabTemplateDetailSideEffect {
    data class ShowBookmarkSnackbar(
        val message: String,
        val isSaved: Boolean,
    ) : HomeTabTemplateDetailSideEffect
}
