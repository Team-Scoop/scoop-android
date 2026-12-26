package com.hachiware.scoop.feature.intake.impl.contract

import android.graphics.Bitmap

internal data class IntakeUiState(
    val image: Bitmap? = null,
    val isLoadingImage: Boolean = false,
    val isGuideVisible: Boolean = false,
    val extractingPrompt: Prompt? = null,
    val selection: ObjectSelection? = null,
    val isSaving: Boolean = false,
    /** 화면 종료를 이미 요청했는지. 전환 중에도 이벤트가 도착할 수 있다. */
    val isLeaving: Boolean = false,
    val error: IntakeError? = null,
) {
    val isBusy: Boolean get() = isLoadingImage || extractingPrompt != null || isSaving
}

/** 이미지 크기에 대한 0..1 비율 좌표. */
internal data class ImagePoint(val x: Float, val y: Float)

/** 사용자가 객체를 가리킨 입력. */
internal sealed interface Prompt {
    val points: List<ImagePoint>

    data class Tap(val point: ImagePoint) : Prompt {
        override val points: List<ImagePoint> = listOf(element = point)
    }

    /** 객체 위를 문지른 선. */
    data class Paint(override val points: List<ImagePoint>) : Prompt

    /** 객체를 둘러싼 선. 끝점에서 시작점까지 직선으로 닫는다. */
    data class Lasso(override val points: List<ImagePoint>) : Prompt
}

/** [prompt]는 객체를 찾는 데 쓴 입력, [contours]는 객체 조각마다의 테두리다. */
internal data class ObjectSelection(
    val prompt: Prompt,
    val contours: List<List<ImagePoint>>,
    val cutout: Cutout,
)

/** 배경을 지운 객체 [bitmap]과, 원본 사진에서 그 왼쪽 위의 픽셀 위치. [id]는 저장한 스티커의 ID가 된다. */
internal data class Cutout(
    val id: String,
    val bitmap: Bitmap,
    val left: Int,
    val top: Int,
)

internal enum class IntakeError { ImageLoadFailed, ObjectNotFound, ExtractionFailed, SaveFailed }
