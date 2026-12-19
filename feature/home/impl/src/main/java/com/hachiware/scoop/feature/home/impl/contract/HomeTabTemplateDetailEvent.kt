package com.hachiware.scoop.feature.home.impl.contract

import com.hachiware.scoop.domain.template.model.TemplateSticker

/** 홈 탭 템플릿 상세 화면에서 발생하는 사용자 및 데이터 이벤트. */
internal sealed interface HomeTabTemplateDetailEvent {
    data class StickersLoaded(val stickers: List<TemplateSticker>) : HomeTabTemplateDetailEvent
    data class StickerClicked(val index: Int) : HomeTabTemplateDetailEvent
    data object HeartClicked : HomeTabTemplateDetailEvent
}
