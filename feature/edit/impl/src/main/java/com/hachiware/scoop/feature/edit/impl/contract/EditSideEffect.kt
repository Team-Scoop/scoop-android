package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.edit.model.PlacedSticker

/** Route가 한 번 처리할 작업. */
internal sealed interface EditSideEffect {
    data object LoadEdit : EditSideEffect
    data object NavigateBack : EditSideEffect

    /** 저장을 시작한 시점의 사진과 스티커를 저장한다. */
    data class SaveImage(val imageUri: String, val stickers: List<PlacedSticker>) : EditSideEffect

    /** 저장한 이미지를 볼 수 있는 앱을 연다. */
    data class OpenImage(val imageUri: String) : EditSideEffect
}
