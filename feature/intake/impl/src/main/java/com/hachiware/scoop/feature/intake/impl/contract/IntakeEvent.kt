package com.hachiware.scoop.feature.intake.impl.contract

import android.graphics.Bitmap

internal sealed interface IntakeEvent {
    data object BackClicked : IntakeEvent
    data class ImagePicked(val imageUri: String) : IntakeEvent
    data class ImageLoaded(val image: Bitmap) : IntakeEvent
    data object ImageLoadFailed : IntakeEvent
    data object GuideFinished : IntakeEvent
    data object ResetClicked : IntakeEvent
    data object SaveClicked : IntakeEvent
    data object StickerSaved : IntakeEvent
    data object SaveFailed : IntakeEvent
    data class PromptGiven(val prompt: Prompt) : IntakeEvent
    data class ObjectExtracted(
        val prompt: Prompt,
        val cutout: Cutout,
        val contours: List<List<ImagePoint>>,
    ) : IntakeEvent

    data object ObjectNotFound : IntakeEvent
    data object ExtractionFailed : IntakeEvent
}
