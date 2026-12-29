package com.hachiware.scoop.data.template.model

import com.hachiware.scoop.data.template.remote.TemplateStickerLocationResponse

/**
 * 템플릿 캔버스에 놓인 스티커.
 *
 * @property size 스티커 원본 크기에 대한 배율.
 * @property centerX 캔버스 왼쪽 끝이 0, 오른쪽 끝이 1인 스티커 중심의 위치.
 * @property centerY 캔버스 위쪽 끝이 0, 아래쪽 끝이 1인 스티커 중심의 위치.
 * @property rotationDegrees 시계 방향으로 돌린 각도.
 */
data class TemplateStickerPlacementModel(
    val imageUrl: String,
    val size: Float,
    val centerX: Float,
    val centerY: Float,
    val rotationDegrees: Float,
)

internal fun TemplateStickerLocationResponse.toTemplateStickerPlacementModel(): TemplateStickerPlacementModel =
    TemplateStickerPlacementModel(
        imageUrl = stickerUrl,
        size = stickerSize.toFloat(),
        centerX = locationX.toFloat(),
        centerY = locationY.toFloat(),
        rotationDegrees = locationRotate.toFloat(),
    )
