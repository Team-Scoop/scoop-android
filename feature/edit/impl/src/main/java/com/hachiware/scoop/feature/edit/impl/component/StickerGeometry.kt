package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.domain.edit.model.StickerTransform
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal val CanvasContainerShape = RoundedCornerShape(
    bottomStart = ScoopRadius.radius24,
    bottomEnd = ScoopRadius.radius24,
)

/** 제스처 중 포인터 위치와 캔버스 크기를 얻기 위해 배치 정보를 리컴포지션 없이 보관한다. */
internal class LayoutCoordinatesHolder {
    var value: LayoutCoordinates? = null
}

/** 비율이 [aspectRatio]인 사진 전체가 캔버스 안에 가장 크게 들어가는 크기다. */
internal fun fittedPhotoSize(aspectRatio: Float, canvasWidth: Float, canvasHeight: Float): Size =
    if (aspectRatio >= canvasWidth / canvasHeight) {
        Size(width = canvasWidth, height = canvasWidth / aspectRatio)
    } else {
        Size(width = canvasHeight * aspectRatio, height = canvasHeight)
    }

/** 이만큼까지는 캔버스 밖으로 나가도 벗어난 것으로 보지 않는다. */
internal val StickerOverflowTolerance = 4.dp

/** 스티커의 보이는 부분이 [area] 크기의 캔버스 밖으로 [tolerancePx]보다 많이 나갔는지 판단한다. */
internal fun StickerOutline.overflows(
    transform: StickerTransform,
    area: IntSize,
    tolerancePx: Float,
): Boolean {
    val side = transform.scale * area.width
    val centerX = transform.centerX * area.width
    val centerY = transform.centerY * area.height
    val bounds = bounds(rotationDegrees = transform.rotationDegrees)
    return centerX + bounds.left * side < -tolerancePx ||
            centerY + bounds.top * side < -tolerancePx ||
            centerX + bounds.right * side > area.width + tolerancePx ||
            centerY + bounds.bottom * side > area.height + tolerancePx
}

/** [area] 크기의 캔버스에 놓인 스티커를 [position]에서 누를 수 있는지 판단한다. 사방에 [insetPx]만큼 넓힌 정사각 영역에서 눌린다. */
internal fun StickerTransform.touchAreaContains(
    position: Offset,
    area: IntSize,
    insetPx: Float,
): Boolean {
    val reach = scale * area.width / 2f + insetPx
    val x = position.x - centerX * area.width
    val y = position.y - centerY * area.height
    val radians = rotationDegrees * PI.toFloat() / 180f
    val cos = cos(x = radians)
    val sin = sin(x = radians)
    return abs(x = x * cos + y * sin) <= reach && abs(x = y * cos - x * sin) <= reach
}

/**
 * 모서리 터치 영역에서 누른 자리가 스티커 가운데의 원형 끌기 영역인지 판단한다. 회전하기 전의 좌표를 받는다.
 * 원은 반지름이 [maxRadiusPx] 이하이고, 작은 스티커에서는 보이는 핸들을 침범하지 않게 줄어든다.
 *
 * @param fromHandleCenter 핸들 중심에서 누른 자리까지의 거리
 * @param corner 핸들이 있는 모서리 방향. 각 좌표는 -1 또는 1이다.
 * @param handleOffsetPx 스티커 중심에서 핸들 중심까지의 가로·세로 거리
 */
internal fun isInCenterDragArea(
    fromHandleCenter: Offset,
    corner: Offset,
    handleOffsetPx: Float,
    handleRadiusPx: Float,
    maxRadiusPx: Float,
): Boolean {
    val handleCenter = corner * handleOffsetPx
    val radius = minOf(a = maxRadiusPx, b = handleCenter.getDistance() - handleRadiusPx)
    return (handleCenter + fromHandleCenter).getDistance() <= radius
}

/** [bounds]가 null이 아니면 그 자리의 캔버스 모양으로 자른다. 그리기 단계에서만 읽는다. */
internal fun Modifier.clipToCanvas(bounds: () -> Rect?): Modifier =
    drawWithContent {
        val canvas = bounds()
        if (canvas == null) {
            drawContent()
            return@drawWithContent
        }
        val path = Path().apply {
            addOutline(
                outline = CanvasContainerShape.createOutline(
                    size = canvas.size,
                    layoutDirection = layoutDirection,
                    density = this@drawWithContent,
                ),
            )
            translate(offset = canvas.topLeft)
        }
        clipPath(path = path) { this@drawWithContent.drawContent() }
    }

/** 크기는 측정 단계, 중심과 [zIndex]는 배치 단계에서 읽어 이동하거나 위로 올릴 때는 다시 놓기만 한다. */
internal fun Modifier.stickerPlacement(
    side: (area: IntSize) -> Float,
    center: (area: IntSize) -> Offset,
    zIndex: () -> Float = { 0f },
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
                zIndex = zIndex(),
            )
        }
    }
