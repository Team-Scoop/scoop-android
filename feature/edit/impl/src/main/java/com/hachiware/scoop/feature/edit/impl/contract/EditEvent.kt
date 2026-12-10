package com.hachiware.scoop.feature.edit.impl.contract

/** 화면 진입 시의 조회 요청, 유스케이스의 조회 결과, 사용자 입력. */
internal sealed interface EditEvent {
    data object RequestEdit : EditEvent
    data class EditLoaded(val title: String) : EditEvent
    data class TitleChanged(val title: String) : EditEvent
    data object NextClicked : EditEvent
    data object BackClicked : EditEvent
    data object StickerToolClicked : EditEvent
    data class StickerCategoryClicked(val category: StickerCategory) : EditEvent
}
