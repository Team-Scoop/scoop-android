package com.hachiware.scoop.feature.intake.impl.contract

import android.graphics.Bitmap

/** 내 스티커 가져오기 화면에서 한 번만 처리할 효과. */
internal sealed interface IntakeSideEffect {
    data object NavigateToBack : IntakeSideEffect
    data object FinishWithSavedSticker : IntakeSideEffect
    data class SaveSticker(val cutout: Cutout) : IntakeSideEffect
    data class LoadImage(val imageUri: String) : IntakeSideEffect
    data class ExtractObject(val image: Bitmap, val lasso: List<ImagePoint>) : IntakeSideEffect
}
