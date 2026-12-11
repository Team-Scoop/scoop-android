package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** 제스처 중 포인터 위치와 캔버스 크기를 얻기 위해 배치 정보를 리컴포지션 없이 보관한다. */
internal class LayoutCoordinatesHolder {
    var value: LayoutCoordinates? = null
}

/**
 * 받은 고정 제약 전체를 차지하고, 스티커 한 변([side])에 프레임 여백을 더한 크기로 내용을 측정해 중심이
 * [center]에 오도록 놓는다. 크기는 측정 단계, 중심은 배치 단계에서 읽어 이동할 때는 다시 놓기만 한다.
 */
internal fun Modifier.stickerPlacement(
    side: (area: IntSize) -> Float,
    center: (area: IntSize) -> Offset,
): Modifier =
    layout { measurable, constraints ->
        val area = IntSize(width = constraints.maxWidth, height = constraints.maxHeight)
        val framedSide = side(area).roundToInt() + StickerFrameInset.roundToPx() * 2
        val placeable = measurable.measure(
            constraints = Constraints.fixed(
                width = framedSide,
                height = framedSide
            )
        )
        layout(width = area.width, height = area.height) {
            val position = center(area)
            placeable.place(
                x = (position.x - framedSide / 2f).roundToInt(),
                y = (position.y - framedSide / 2f).roundToInt(),
            )
        }
    }

/** 원점을 중심으로 [degrees]만큼 시계 방향으로 회전한다. */
internal fun Offset.rotate(degrees: Float): Offset {
    val radians = degrees * PI.toFloat() / 180f
    val cos = cos(radians)
    val sin = sin(radians)
    return Offset(x = x * cos - y * sin, y = x * sin + y * cos)
}
