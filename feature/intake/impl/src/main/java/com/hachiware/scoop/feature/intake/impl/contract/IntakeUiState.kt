package com.hachiware.scoop.feature.intake.impl.contract

import android.graphics.Bitmap

/** 내 스티커 가져오기 화면의 UI 상태. */
internal data class IntakeUiState(
    val image: Bitmap? = null,
    val isLoadingImage: Boolean = false,
    /** 사진을 고른 직후의 선택 방법 안내를 보여 줄지. */
    val isGuideVisible: Boolean = false,
    /** 객체를 추출하고 있는 올가미. 추출 중이 아니면 null이다. */
    val extractingLasso: List<ImagePoint>? = null,
    /** 마지막으로 추출한 객체의 테두리. 새로 올가미를 그리면 비운다. */
    val outline: ObjectOutline? = null,
    /** 추출한 객체. 최근 것이 앞에 온다. */
    val objects: List<Bitmap> = emptyList(),
    val error: IntakeError? = null,
) {
    val isBusy: Boolean get() = isLoadingImage || extractingLasso != null
}

/** 이미지 크기에 대한 0..1 비율 좌표. */
internal data class ImagePoint(val x: Float, val y: Float)

/** 객체를 두른 올가미 [lasso]와, 객체 조각마다의 테두리 [contours]. */
internal data class ObjectOutline(
    val lasso: List<ImagePoint>,
    val contours: List<List<ImagePoint>>,
)

internal enum class IntakeError { ImageLoadFailed, ObjectNotFound, ExtractionFailed }
