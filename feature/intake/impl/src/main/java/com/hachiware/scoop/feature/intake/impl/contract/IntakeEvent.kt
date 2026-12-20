package com.hachiware.scoop.feature.intake.impl.contract

import android.graphics.Bitmap

/** 내 스티커 가져오기 화면에서 발생하는 사용자·시스템 이벤트. */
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
    data class LassoDrawn(val points: List<ImagePoint>) : IntakeEvent
    data class ObjectExtracted(
        val cutout: Cutout,
        val contours: List<List<ImagePoint>>,
    ) : IntakeEvent
    data object ObjectNotFound : IntakeEvent
    data object ExtractionFailed : IntakeEvent
}
