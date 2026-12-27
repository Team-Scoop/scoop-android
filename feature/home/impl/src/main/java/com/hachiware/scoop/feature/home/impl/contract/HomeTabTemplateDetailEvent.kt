package com.hachiware.scoop.feature.home.impl.contract

import com.hachiware.scoop.domain.template.model.TemplateDetailSticker

/** 홈 탭 템플릿 상세 화면에서 발생하는 사용자 및 데이터 이벤트. */
internal sealed interface HomeTabTemplateDetailEvent {
    data class StickersLoaded(val stickers: List<TemplateDetailSticker>) : HomeTabTemplateDetailEvent
    data class BookmarkStateLoaded(val isBookmarked: Boolean) : HomeTabTemplateDetailEvent
    data object BookmarkUpdateStarted : HomeTabTemplateDetailEvent
    data class BookmarkUpdateSucceeded(val isBookmarked: Boolean) : HomeTabTemplateDetailEvent
    data object BookmarkUpdateFailed : HomeTabTemplateDetailEvent
}
