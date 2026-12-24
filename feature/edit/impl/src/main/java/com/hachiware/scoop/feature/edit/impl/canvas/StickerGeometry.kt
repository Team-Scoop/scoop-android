package com.hachiware.scoop.feature.edit.impl.canvas

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.feature.edit.impl.sticker.StickerOutline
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

/** 비율이 [aspectRatio]인 사진 전체가 캔버스 안에 가장 크게 들어가는 크기다. 캔버스에 자리가 없으면 0이다. */
internal fun fittedPhotoSize(aspectRatio: Float, canvasWidth: Float, canvasHeight: Float): Size =
    when {
        // 낮은 창에서 스티커 패널을 열면 캔버스 높이가 0이 될 수 있고, 그대로 나누면 NaN이 된다.
        canvasWidth <= 0f || canvasHeight <= 0f -> Size.Zero
        aspectRatio >= canvasWidth / canvasHeight -> Size(
            width = canvasWidth,
            height = canvasWidth / aspectRatio
        )

        else -> Size(width = canvasHeight * aspectRatio, height = canvasHeight)
    }

/** 이보다 좁게 남는 틈은 선처럼 보이므로 캔버스를 늘려 채운다. */
private val CanvasGapTolerance = 1.dp

/** 비율이 [aspectRatio]이고 가장 크게 들어가는 캔버스 크기다. 남는 틈이 [gapTolerancePx] 이하이면 틈까지 채운다. */
internal fun filledCanvasSize(
    maxWidth: Int,
    maxHeight: Int,
    aspectRatio: Float,
    gapTolerancePx: Float,
): IntSize {
    val width = (maxHeight * aspectRatio).roundToInt()
    val height = (maxWidth / aspectRatio).roundToInt()
    return IntSize(
        width = if (width >= maxWidth - gapTolerancePx) maxWidth else width,
        height = if (height >= maxHeight - gapTolerancePx) maxHeight else height,
    )
}

/** 주어진 자리에서 좌우나 상하 중 한쪽이 가득 차게 한다. */
internal fun Modifier.canvasSize(aspectRatio: Float): Modifier =
    layout { measurable, constraints ->
        val size = filledCanvasSize(
            maxWidth = constraints.maxWidth,
            maxHeight = constraints.maxHeight,
            aspectRatio = aspectRatio,
            gapTolerancePx = CanvasGapTolerance.toPx(),
        )
        val placeable = measurable.measure(
            constraints = Constraints.fixed(width = size.width, height = size.height),
        )
        layout(width = size.width, height = size.height) { placeable.place(x = 0, y = 0) }
    }

/** [area]가 차지하는 자리를 이 레이어 기준으로 바꾼다. 알 수 없으면 레이어 전체로 본다. */
internal fun LayoutCoordinates.boundsOf(area: LayoutCoordinates?): Rect =
    area?.takeIf { coordinates -> coordinates.isAttached }
        ?.let { coordinates ->
            localBoundingBoxOf(sourceCoordinates = coordinates, clipBounds = false)
        }
        ?: size.toSize().toRect()

/** 중심이 [area] 밖으로 더 나가지 않게 한다. [origin]부터 이미 밖에 있었으면 끌어당기지는 않는다. */
internal fun StickerTransform.keptInMovableArea(
    origin: StickerTransform,
    layer: LayoutCoordinates?,
    area: LayoutCoordinates?,
): StickerTransform {
    if (layer == null || !layer.isAttached || area == null || !area.isAttached) return this
    val bounds = layer.boundsOf(area = area)
    val width = layer.size.width.toFloat()
    val height = layer.size.height.toFloat()
    return copy(
        centerX = centerX.coerceIn(
            minimumValue = minOf(a = bounds.left / width, b = origin.centerX),
            maximumValue = maxOf(a = bounds.right / width, b = origin.centerX),
        ),
        centerY = centerY.coerceIn(
            minimumValue = minOf(a = bounds.top / height, b = origin.centerY),
            maximumValue = maxOf(a = bounds.bottom / height, b = origin.centerY),
        ),
    )
}

/** [pivot]을 제자리에 둔 채 [zoom]배로 키우고 [rotationDegrees]만큼 돌렸을 때 이 점이 옮겨 가는 곳이다. */
internal fun Offset.transformedAround(pivot: Offset, zoom: Float, rotationDegrees: Float): Offset {
    val from = (this - pivot) * zoom
    val radians = rotationDegrees * PI.toFloat() / 180f
    val cos = cos(x = radians)
    val sin = sin(x = radians)
    return pivot + Offset(x = from.x * cos - from.y * sin, y = from.x * sin + from.y * cos)
}

/**
 * 사진이 저장되는 [canvasSize] 크기의 캔버스에서 사라지지 않을 만큼만 옮길 수 있게 한다. [fitted]는 배율이 1일 때의 크기다.
 * 배율이 1 이하이면 중심이 캔버스 안에 있어야 하고, 확대하면 커진 만큼 더 멀리 옮길 수 있다.
 */
internal fun StickerTransform.photoKeptInCanvas(
    fitted: Size,
    canvasSize: IntSize
): StickerTransform {
    if (canvasSize.width == 0 || canvasSize.height == 0) return this
    val width = canvasSize.width.toFloat()
    val height = canvasSize.height.toFloat()
    val center = photoCenterKeptIn(
        area = canvasSize.toSize().toRect(),
        center = Offset(x = centerX * width, y = centerY * height),
        fitted = fitted,
        scale = scale,
        rotationDegrees = rotationDegrees,
    )
    return copy(centerX = center.x / width, centerY = center.y / height)
}

/**
 * 사진 가장자리에서 [fitted]의 절반만큼 안쪽인 사각형이 [area]에 닿도록 중심을 가장 가까운 곳으로 옮긴다.
 * 그래서 확대해도 가장자리에 남는 폭은 배율이 1일 때와 같다.
 */
internal fun photoCenterKeptIn(
    area: Rect,
    center: Offset,
    fitted: Size,
    scale: Float,
    rotationDegrees: Float,
): Offset {
    val growth = (scale - 1f).coerceAtLeast(minimumValue = 0f) / 2f
    val reachX = fitted.width * growth
    val reachY = fitted.height * growth
    val radians = rotationDegrees * PI.toFloat() / 180f
    val cos = cos(x = radians)
    val sin = sin(x = radians)

    fun toPhoto(point: Offset): Offset = (point - center).let { from ->
        Offset(x = from.x * cos + from.y * sin, y = from.y * cos - from.x * sin)
    }

    fun toArea(point: Offset): Offset =
        center + Offset(x = point.x * cos - point.y * sin, y = point.x * sin + point.y * cos)

    // 두 사각형의 변 방향 가운데 하나라도 떨어져 보이면 닿지 않은 것이다.
    val fromArea = center - area.center
    val fromPhoto = toPhoto(point = area.center)
    val absCos = abs(x = cos)
    val absSin = abs(x = sin)
    val halfWidth = area.width / 2f
    val halfHeight = area.height / 2f
    val touches = abs(x = fromArea.x) <= halfWidth + reachX * absCos + reachY * absSin &&
            abs(x = fromArea.y) <= halfHeight + reachX * absSin + reachY * absCos &&
            abs(x = fromPhoto.x) <= reachX + halfWidth * absCos + halfHeight * absSin &&
            abs(x = fromPhoto.y) <= reachY + halfWidth * absSin + halfHeight * absCos
    if (touches) return center

    // 떨어진 두 사각형의 가장 가까운 두 점 가운데 하나는 꼭짓점이다.
    val fromAreaCorners = listOf(area.topLeft, area.topRight, area.bottomRight, area.bottomLeft)
        .map { corner ->
            val point = toPhoto(point = corner)
            val nearest = Offset(
                x = point.x.coerceIn(minimumValue = -reachX, maximumValue = reachX),
                y = point.y.coerceIn(minimumValue = -reachY, maximumValue = reachY),
            )
            corner - toArea(point = nearest)
        }
    val fromPhotoCorners = listOf(
        Offset(x = -reachX, y = -reachY),
        Offset(x = reachX, y = -reachY),
        Offset(x = reachX, y = reachY),
        Offset(x = -reachX, y = reachY),
    ).map { point ->
        val corner = toArea(point = point)
        val nearest = Offset(
            x = corner.x.coerceIn(minimumValue = area.left, maximumValue = area.right),
            y = corner.y.coerceIn(minimumValue = area.top, maximumValue = area.bottom),
        )
        nearest - corner
    }
    return center + (fromAreaCorners + fromPhotoCorners).minBy { shift -> shift.getDistanceSquared() }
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

/** 배율이 1일 때 [fitted] 크기인 사진이 [area] 크기의 캔버스 밖으로 [tolerancePx]보다 많이 나갔는지 판단한다. */
internal fun StickerTransform.photoOverflows(
    fitted: Size,
    area: IntSize,
    tolerancePx: Float,
): Boolean {
    val radians = rotationDegrees * PI.toFloat() / 180f
    val cos = abs(x = cos(x = radians))
    val sin = abs(x = sin(x = radians))
    val halfWidth = (fitted.width * cos + fitted.height * sin) * scale / 2f
    val halfHeight = (fitted.width * sin + fitted.height * cos) * scale / 2f
    val x = centerX * area.width
    val y = centerY * area.height
    return x - halfWidth < -tolerancePx ||
            y - halfHeight < -tolerancePx ||
            x + halfWidth > area.width + tolerancePx ||
            y + halfHeight > area.height + tolerancePx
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
