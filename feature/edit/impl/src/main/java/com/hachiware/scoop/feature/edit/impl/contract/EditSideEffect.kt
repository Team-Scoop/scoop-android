package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.sticker.model.Usage
import com.hachiware.scoop.feature.edit.impl.export.EditExport

internal sealed interface EditSideEffect {
    data object LoadEdit : EditSideEffect
    data object ObserveMyStickers : EditSideEffect
    data class LoadPhotoColors(val imageUri: String) : EditSideEffect
    data class LoadTemplateStickers(val templateId: Long) : EditSideEffect
    data object CancelTemplateStickers : EditSideEffect
    data class LoadRemoteSticker(val request: RemoteStickerRequest) : EditSideEffect
    data object CancelRemoteStickers : EditSideEffect
    data class RecordStickerUsage(val usage: Usage) : EditSideEffect
    data class RecordTemplateUsage(val templateId: Long) : EditSideEffect
    data object NavigateBack : EditSideEffect
    data class SaveImage(val export: EditExport) : EditSideEffect
    data class OpenImage(val imageUri: String) : EditSideEffect
    data class CreateStoryImage(val export: EditExport) : EditSideEffect
    data class CreateShareSheetImage(val export: EditExport) : EditSideEffect
    data class OpenInstagramStory(val imageUri: String) : EditSideEffect
    data class OpenShareSheet(val imageUri: String) : EditSideEffect
    data object OpenPlayStore : EditSideEffect
}
