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
    /** 올가미로 선택한 객체. 선택 전이거나 초기화하면 null이다. */
    val selection: ObjectSelection? = null,
    val error: IntakeError? = null,
) {
    val isBusy: Boolean get() = isLoadingImage || extractingLasso != null
}

/** 이미지 크기에 대한 0..1 비율 좌표. */
internal data class ImagePoint(val x: Float, val y: Float)

/** 객체를 두른 올가미 [lasso]와, 객체 조각마다의 테두리 [contours], 배경을 지운 객체 [cutout]. */
internal data class ObjectSelection(
    val lasso: List<ImagePoint>,
    val contours: List<List<ImagePoint>>,
    val cutout: Cutout,
)

/** 배경을 지운 객체 [bitmap]과, 원본 사진에서 그 왼쪽 위의 픽셀 위치. */
internal data class Cutout(
    val bitmap: Bitmap,
    val left: Int,
    val top: Int,
)

internal enum class IntakeError { ImageLoadFailed, ObjectNotFound, ExtractionFailed }
