package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.domain.edit.model.StickerTransform
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * 스티커 레이어의 사용자 입력이다. 제스처 하나는 [onGestureStart]로 시작하고, 손을 떼면 최종 위치·크기·회전을
 * [onTransformCommit]으로 한 번 전달한다. 제스처 도중의 변화는 레이어가 직접 그린다.
 */
internal data class StickerLayerCallbacks(
    val onGestureStart: (id: Long) -> Unit,
    val onTransformCommit: (id: Long, transform: StickerTransform) -> Unit,
    val onDuplicateClick: (id: Long) -> Unit,
    val onCanvasTap: () -> Unit,
) {
    companion object {
        val None = StickerLayerCallbacks(
            onGestureStart = {},
            onTransformCommit = { _, _ -> },
            onDuplicateClick = {},
            onCanvasTap = {},
        )
    }
}

/**
 * 사진 표시 영역과 같은 크기로 겹쳐 스티커를 그린다. 위치·크기는 이 레이어 크기에 대한 비율이라
 * 캔버스가 줄거나 늘어나면 스티커도 같은 비율로 따라 움직인다. 핸들은 스티커 크기와 관계없이 같은 크기다.
 *
 * 스티커의 위치·크기는 레이아웃 단계에서, 회전은 그리기 단계에서 읽는다. 그래서 제스처 도중이나 캔버스 크기가
 * 바뀌는 동안에는 리컴포지션 없이 다시 배치하거나 다시 그리기만 한다. 리컴포지션은 스티커 추가·선택·커밋처럼
 * 상태가 바뀔 때만 일어난다.
 *
 * 레이어가 그려진 뒤에 새로 생긴 스티커는 살짝 넘쳤다가 제 크기로 돌아오며 나타난다.
 *
 * [interactive]가 false이면 선택 핸들을 숨기고 입력을 받지 않는다.
 * 스티커 본문은 한 손가락으로 이동, 두 손가락으로 이동·크기 조절·회전하고, 우하단 핸들을 끌면 중심을 기준으로
 * 크기와 회전을 함께 바꾼다. 스티커가 없는 곳을 탭하면 선택을 해제한다.
 */
@Composable
internal fun EditStickerLayer(
    stickers: List<PlacedSticker>,
    selectedStickerId: Long?,
    interactive: Boolean,
    callbacks: StickerLayerCallbacks,
    modifier: Modifier = Modifier,
) {
    val currentCallbacks by rememberUpdatedState(newValue = callbacks)
    val layerCoordinates = remember { LayoutCoordinatesHolder() }
    // 레이어가 처음 그려질 때 이미 있던 스티커는 등장 애니메이션 없이 보여준다.
    val initialStickerIds = remember { stickers.map { sticker -> sticker.id }.toSet() }

    Box(
        modifier = modifier
            .onPlaced { coordinates -> layerCoordinates.value = coordinates }
            .then(
                other = if (interactive) {
                    Modifier.pointerInput(key1 = Unit) {
                        detectTapGestures { currentCallbacks.onCanvasTap() }
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        stickers.forEach { sticker ->
            key(sticker.id) {
                PlacedStickerItem(
                    sticker = sticker,
                    selected = interactive && sticker.id == selectedStickerId,
                    interactive = interactive,
                    animateAppearance = sticker.id !in initialStickerIds,
                    layerCoordinates = layerCoordinates,
                    callbacks = callbacks,
                    modifier = Modifier.matchParentSize(),
                )
            }
        }
    }
}

/** 제스처 중 포인터 위치와 캔버스 크기를 얻기 위해 배치 정보를 리컴포지션 없이 보관한다. */
private class LayoutCoordinatesHolder {
    var value: LayoutCoordinates? = null
}

/**
 * 스티커 하나다. [modifier]로 캔버스 크기의 고정 제약을 받아 그 크기를 기준으로 스스로 배치한다.
 * 제스처 도중의 위치는 [liveTransform]에만 담아 그리고, 손을 떼면 커밋한다. 커밋 결과가 상태로 돌아오면 비운다.
 */
@Composable
private fun PlacedStickerItem(
    sticker: PlacedSticker,
    selected: Boolean,
    interactive: Boolean,
    animateAppearance: Boolean,
    layerCoordinates: LayoutCoordinatesHolder,
    callbacks: StickerLayerCallbacks,
    modifier: Modifier = Modifier,
) {
    val stickerId = sticker.id
    val committedTransform by rememberUpdatedState(newValue = sticker.transform)
    val currentCallbacks by rememberUpdatedState(newValue = callbacks)
    var liveTransform by remember { mutableStateOf<StickerTransform?>(value = null) }
    val transform = remember { { liveTransform ?: committedTransform } }
    val handleCoordinates = remember { LayoutCoordinatesHolder() }

    val appearScale = remember { Animatable(initialValue = if (animateAppearance) AppearStartScale else 1f) }

    LaunchedEffect(key1 = sticker.transform) { liveTransform = null }
    LaunchedEffect(key1 = Unit) {
        appearScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    fun updateLive(canvasPan: Offset, zoom: Float, rotation: Float) {
        val canvasSize = layerCoordinates.value?.size ?: return
        if (canvasSize.width == 0 || canvasSize.height == 0) return
        liveTransform = transform().transformed(
            panX = canvasPan.x / canvasSize.width,
            panY = canvasPan.y / canvasSize.height,
            zoom = zoom,
            rotationDelta = rotation,
        )
    }

    fun commitLive() {
        liveTransform?.let { live -> currentCallbacks.onTransformCommit(stickerId, live) }
    }

    StickerSelectionFrame(
        selected = selected,
        onDuplicateClick = { currentCallbacks.onDuplicateClick(stickerId) },
        modifier = modifier
            .stickerPlacement(transform = transform)
            .graphicsLayer { rotationZ = transform().rotationDegrees }
            .then(
                other = if (interactive) {
                    Modifier.pointerInput(key1 = stickerId) {
                        detectStickerTransformGestures(
                            onStart = { currentCallbacks.onGestureStart(stickerId) },
                            onTransform = { pan, zoom, rotation ->
                                // 회전된 스티커 기준의 이동량을 캔버스 기준으로 되돌린다.
                                updateLive(
                                    canvasPan = pan.rotate(degrees = transform().rotationDegrees),
                                    zoom = zoom,
                                    rotation = rotation,
                                )
                            },
                            onEnd = ::commitLive,
                        )
                    }
                } else {
                    Modifier
                },
            ),
        resizeHandleModifier = Modifier
            .onPlaced { coordinates -> handleCoordinates.value = coordinates }
            .pointerInput(key1 = stickerId) {
                detectResizeGestures(
                    toLayerPosition = { position ->
                        val layer = layerCoordinates.value
                        val handle = handleCoordinates.value
                        if (layer == null || handle == null || !layer.isAttached || !handle.isAttached) {
                            null
                        } else {
                            layer.localPositionOf(sourceCoordinates = handle, relativeToSource = position)
                        }
                    },
                    center = {
                        val canvasSize = layerCoordinates.value?.size
                        val current = transform()
                        if (canvasSize == null) {
                            null
                        } else {
                            Offset(x = current.centerX * canvasSize.width, y = current.centerY * canvasSize.height)
                        }
                    },
                    onStart = { currentCallbacks.onGestureStart(stickerId) },
                    onTransform = { zoom, rotation ->
                        updateLive(canvasPan = Offset.Zero, zoom = zoom, rotation = rotation)
                    },
                    onEnd = ::commitLive,
                )
            },
    ) {
        Image(
            painter = painterResource(id = stickerDrawableRes(stickerKey = sticker.stickerKey)),
            contentDescription = "캔버스 스티커",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = appearScale.value
                    scaleY = appearScale.value
                },
        )
    }
}

/** 등장 애니메이션을 시작하는 크기 비율이다. */
private const val AppearStartScale = 0.6f

/**
 * 받은 고정 제약을 캔버스 크기로 보고, 스티커 한 변(캔버스 너비 × 배율)에 프레임 여백을 더한 크기로 내용을 측정해
 * 스티커 중심이 비율 좌표에 오도록 놓는다. 배율은 측정 단계, 중심은 배치 단계에서 읽어 이동할 때는 다시 놓기만 한다.
 */
private fun Modifier.stickerPlacement(transform: () -> StickerTransform): Modifier =
    layout { measurable, constraints ->
        val canvasWidth = constraints.maxWidth
        val canvasHeight = constraints.maxHeight
        val side = (transform().scale * canvasWidth).roundToInt() + StickerFrameInset.roundToPx() * 2
        val placeable = measurable.measure(constraints = Constraints.fixed(width = side, height = side))
        layout(width = canvasWidth, height = canvasHeight) {
            val current = transform()
            placeable.place(
                x = (current.centerX * canvasWidth - side / 2f).roundToInt(),
                y = (current.centerY * canvasHeight - side / 2f).roundToInt(),
            )
        }
    }

/**
 * 한 손가락 이동과 두 손가락 이동·확대·회전을 처리한다. 누르는 순간 시작을 알리고, 모든 손가락을 떼거나
 * 다른 입력이 이벤트를 가져가거나 입력이 취소되면 끝을 알린다. 이동량은 이 요소의 로컬(회전된) 좌표 기준이다.
 */
private suspend fun PointerInputScope.detectStickerTransformGestures(
    onStart: () -> Unit,
    onTransform: (pan: Offset, zoom: Float, rotation: Float) -> Unit,
    onEnd: () -> Unit,
) {
    awaitEachGesture {
        val down = awaitFirstDown()
        down.consume()
        onStart()
        // 단계 전환 등으로 입력이 취소되어도 그때까지의 변화를 커밋한다.
        try {
            while (true) {
                val event = awaitPointerEvent()
                if (event.changes.any { change -> change.isConsumed }) break
                val zoom = event.calculateZoom()
                val rotation = event.calculateRotation()
                val pan = event.calculatePan()
                if (zoom != 1f || rotation != 0f || pan != Offset.Zero) {
                    onTransform(pan, zoom, rotation)
                }
                event.changes.forEach { change -> if (change.positionChanged()) change.consume() }
                if (event.changes.none { change -> change.pressed }) break
            }
        } finally {
            onEnd()
        }
    }
}

/**
 * 크기 조절 핸들 드래그를 스티커 중심 기준의 배율과 회전 변화로 바꾼다.
 * 포인터 위치는 [toLayerPosition]으로 레이어 좌표로 옮겨 계산하므로 스티커가 회전·확대되어도 흔들리지 않는다.
 */
private suspend fun PointerInputScope.detectResizeGestures(
    toLayerPosition: (Offset) -> Offset?,
    center: () -> Offset?,
    onStart: () -> Unit,
    onTransform: (zoom: Float, rotation: Float) -> Unit,
    onEnd: () -> Unit,
) {
    awaitEachGesture {
        val down = awaitFirstDown()
        down.consume()
        onStart()
        var previous = toLayerPosition(down.position)
        // 단계 전환 등으로 입력이 취소되어도 그때까지의 변화를 커밋한다.
        try {
            while (true) {
                val change: PointerInputChange = awaitPointerEvent().changes
                    .firstOrNull { change -> change.id == down.id } ?: break
                if (!change.pressed) break
                val current = toLayerPosition(change.position)
                val origin = center()
                if (previous != null && current != null && origin != null) {
                    val previousVector = previous - origin
                    val currentVector = current - origin
                    val previousDistance = previousVector.getDistance()
                    if (previousDistance > MinResizeDistancePx) {
                        onTransform(
                            currentVector.getDistance() / previousDistance,
                            angleBetween(from = previousVector, to = currentVector),
                        )
                    }
                }
                previous = current
                change.consume()
            }
        } finally {
            onEnd()
        }
    }
}

/** 중심에 너무 가까우면 배율이 튀므로 계산하지 않는다. */
private const val MinResizeDistancePx = 1f

private fun Offset.rotate(degrees: Float): Offset {
    val radians = degrees * PI.toFloat() / 180f
    val cos = cos(radians)
    val sin = sin(radians)
    return Offset(x = x * cos - y * sin, y = x * sin + y * cos)
}

/** [from]에서 [to]로 시계 방향 회전한 각도(-180..180)다. */
private fun angleBetween(from: Offset, to: Offset): Float {
    val radians = atan2(y = to.y, x = to.x) - atan2(y = from.y, x = from.x)
    var degrees = radians * 180f / PI.toFloat()
    if (degrees > 180f) degrees -= 360f
    if (degrees < -180f) degrees += 360f
    return degrees
}

@Preview(name = "EditStickerLayer", showBackground = true, widthDp = 320, heightDp = 400)
@Composable
private fun EditStickerLayerPreview() {
    EditStickerLayer(
        stickers = listOf(
            PlacedSticker(
                id = 0L,
                stickerKey = "Minimal_0",
                transform = StickerTransform(centerX = 0.35f, centerY = 0.35f, scale = 0.3f, rotationDegrees = -15f),
            ),
            PlacedSticker(
                id = 1L,
                stickerKey = "Minimal_0",
                transform = StickerTransform(centerX = 0.7f, centerY = 0.65f, scale = 0.25f, rotationDegrees = 10f),
            ),
        ),
        selectedStickerId = 1L,
        interactive = true,
        callbacks = StickerLayerCallbacks.None,
        modifier = Modifier
            .fillMaxSize()
            .background(color = ScoopColors.bgBase),
    )
}
