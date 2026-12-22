package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.edit.model.PlacedSticker

internal sealed interface EditSideEffect {
    data object LoadEdit : EditSideEffect
    data object ObserveMyStickers : EditSideEffect
    data class LoadBackgroundGradient(val imageUri: String) : EditSideEffect
    data object NavigateBack : EditSideEffect
    data class SaveImage(val imageUri: String, val stickers: List<PlacedSticker>) : EditSideEffect
    data class OpenImage(val imageUri: String) : EditSideEffect
    data class CreateStoryImage(val imageUri: String, val stickers: List<PlacedSticker>) :
        EditSideEffect

    data class CreateShareSheetImage(val imageUri: String, val stickers: List<PlacedSticker>) :
        EditSideEffect

    data class OpenInstagramStory(val imageUri: String) : EditSideEffect
    data class OpenShareSheet(val imageUri: String) : EditSideEffect
    data object OpenPlayStore : EditSideEffect
}
