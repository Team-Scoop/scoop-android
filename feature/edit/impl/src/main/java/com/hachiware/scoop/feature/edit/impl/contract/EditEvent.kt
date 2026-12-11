package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.edit.model.StickerTransform

/** 화면 진입 시의 조회 요청, 유스케이스의 조회 결과, 사용자 입력. */
internal sealed interface EditEvent {
    data object RequestEdit : EditEvent
    data class EditLoaded(val title: String) : EditEvent
    data class TitleChanged(val title: String) : EditEvent
    data object NextClicked : EditEvent
    data object BackClicked : EditEvent

    /** 편집 중단 팝업에서 계속 편집하기를 눌렀거나 팝업을 닫았다. */
    data object ExitPopupDismissed : EditEvent

    /** 편집 중단 팝업에서 나가기를 눌렀다. */
    data object ExitConfirmed : EditEvent
    data object StickerToolClicked : EditEvent
    data class StickerCategoryClicked(val category: StickerCategory) : EditEvent
    data class StickerAdded(val stickerKey: String) : EditEvent
    data class StickerGestureStarted(val id: Long) : EditEvent

    /** 제스처 하나가 끝난 뒤의 최종 위치·크기·회전이다. 제스처 도중의 변화는 화면이 직접 그린다. */
    data class StickerTransformCommitted(val id: Long, val transform: StickerTransform) : EditEvent
    data class StickerDuplicateClicked(val id: Long) : EditEvent
    data class StickerDeleted(val id: Long) : EditEvent
    data object CanvasTapped : EditEvent
    data object UndoClicked : EditEvent
    data object RedoClicked : EditEvent
    data object SaveClicked : EditEvent

    /** 이미지 쓰기와 미디어 저장소 반영이 모두 끝났다. */
    data class SaveSucceeded(val imageUri: String) : EditEvent
    data object SaveFailed : EditEvent

    /** 저장 결과를 보여주는 시간이 끝났다. */
    data object SaveResultDismissed : EditEvent

    /** 저장 결과 토스트에서 갤러리 바로가기를 눌렀다. */
    data object OpenSavedImageClicked : EditEvent
}
