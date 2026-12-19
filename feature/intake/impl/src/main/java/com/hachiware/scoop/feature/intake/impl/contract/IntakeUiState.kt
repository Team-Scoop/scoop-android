package com.hachiware.scoop.feature.intake.impl.contract

import android.graphics.Bitmap

/** 내 스티커 가져오기 화면의 UI 상태. */
internal data class IntakeUiState(
    val image: Bitmap? = null,
    val isLoadingImage: Boolean = false,
    /** 객체를 추출하고 있는 올가미. 추출 중이 아니면 null이다. */
    val extractingLasso: List<ImagePoint>? = null,
    /** 추출한 객체. 최근 것이 앞에 온다. */
    val objects: List<Bitmap> = emptyList(),
    val error: IntakeError? = null,
) {
    val isBusy: Boolean get() = isLoadingImage || extractingLasso != null
}

/** 이미지 크기에 대한 0..1 비율 좌표. */
internal data class ImagePoint(val x: Float, val y: Float)

internal enum class IntakeError { ImageLoadFailed, ObjectNotFound, ExtractionFailed }
