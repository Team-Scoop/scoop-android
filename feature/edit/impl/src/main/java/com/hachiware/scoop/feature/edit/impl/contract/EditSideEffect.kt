package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.edit.model.PlacedSticker

/** Route가 한 번 처리할 작업. */
internal sealed interface EditSideEffect {
    data object LoadEdit : EditSideEffect

    /** [imageUri] 사진에서 배경색을 뽑는다. */
    data class LoadBackgroundGradient(val imageUri: String) : EditSideEffect
    data object NavigateBack : EditSideEffect

    /** 저장을 시작한 시점의 사진과 스티커를 저장한다. */
    data class SaveImage(val imageUri: String, val stickers: List<PlacedSticker>) : EditSideEffect

    /** 저장한 이미지를 볼 수 있는 앱을 연다. */
    data class OpenImage(val imageUri: String) : EditSideEffect

    /** 공유를 시작한 시점의 사진과 스티커로 스토리에 보낼 이미지를 만든다. */
    data class CreateStoryImage(val imageUri: String, val stickers: List<PlacedSticker>) :
        EditSideEffect

    /** [imageUri]의 이미지를 담아 인스타그램 스토리 작성 화면을 연다. */
    data class OpenInstagramStory(val imageUri: String) : EditSideEffect

    /** 플레이 스토어의 인스타그램 페이지를 연다. */
    data object OpenPlayStore : EditSideEffect
}
