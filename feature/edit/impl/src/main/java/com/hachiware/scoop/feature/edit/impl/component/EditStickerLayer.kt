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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopStickerSelectionFrame
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.domain.edit.model.StickerTransform
import kotlin.math.PI
import kotlin.math.atan2

internal data class StickerLayerCallbacks(
    val onGestureStart: (id: Long) -> Unit,
    val onTransformCommit: (id: Long, transform: StickerTransform) -> Unit,
    val onDuplicateClick: (id: Long) -> Unit,
    val onDelete: (id: Long) -> Unit,
    val onCanvasTap: () -> Unit,
) {
    companion object {
        val None = StickerLayerCallbacks(
            onGestureStart = {},
            onTransformCommit = { _, _ -> },
            onDuplicateClick = {},
            onDelete = {},
            onCanvasTap = {},
        )
    }
}

/**
 * 제스처 도중이나 캔버스 크기가 바뀌는 동안 리컴포지션이 일어나지 않도록
 * 스티커의 위치·크기는 레이아웃 단계에서, 회전은 그리기 단계에서 읽는다.
 */
@Composable
internal fun EditStickerLayer(
    stickers: List<PlacedSticker>,
    selectedStickerId: Long?,
    interactive: Boolean,
    callbacks: StickerLayerCallbacks,
    deleteState: StickerDeleteState,
    movableArea: () -> LayoutCoordinates?,
    modifier: Modifier = Modifier,
) {
    val currentCallbacks by rememberUpdatedState(newValue = callbacks)
    val layerCoordinates = remember { LayoutCoordinatesHolder() }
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
                    deleteState = deleteState,
                    movableArea = movableArea,
                    modifier = Modifier.matchParentSize(),
                )
            }
        }
    }
}

/** 삭제 모드에서는 [StickerDeleteArea]가 위에서 대신 그리므로 숨긴 채 입력만 받는다. */
@Composable
private fun PlacedStickerItem(
    sticker: PlacedSticker,
    selected: Boolean,
    interactive: Boolean,
    animateAppearance: Boolean,
    layerCoordinates: LayoutCoordinatesHolder,
    callbacks: StickerLayerCallbacks,
    deleteState: StickerDeleteState,
    movableArea: () -> LayoutCoordinates?,
    modifier: Modifier = Modifier,
) {
    val stickerId = sticker.id
    val committedTransform by rememberUpdatedState(newValue = sticker.transform)
    val currentCallbacks by rememberUpdatedState(newValue = callbacks)
    var liveTransform by remember { mutableStateOf<StickerTransform?>(value = null) }
    val transform = remember { { liveTransform ?: committedTransform } }
    val handleCoordinates = remember { LayoutCoordinatesHolder() }
    val bodyCoordinates = remember { LayoutCoordinatesHolder() }
    val currentMovableArea by rememberUpdatedState(newValue = movableArea)
    val hapticFeedback = LocalHapticFeedback.current
    // Reducer가 삭제 요청을 항상 반영한다고 가정한다. 무시하는 분기가 생기면 숨김이 풀리지 않는다.
    var deleted by remember { mutableStateOf(value = false) }
    val isHeld by remember { derivedStateOf { deleteState.heldSticker?.id == stickerId } }

    val appearScale =
        remember { Animatable(initialValue = if (animateAppearance) AppearStartScale else 1f) }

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

    // 중심이 이동 가능 영역 밖으로 더 나가지 않게 한다. 이미 밖에 있던 스티커를 끌어당기지는 않는다.
    fun StickerTransform.keptInMovableArea(): StickerTransform {
        val layer =
            layerCoordinates.value?.takeIf { coordinates -> coordinates.isAttached } ?: return this
        val area =
            currentMovableArea()?.takeIf { coordinates -> coordinates.isAttached } ?: return this
        val bounds = layer.localBoundingBoxOf(sourceCoordinates = area, clipBounds = false)
        val width = layer.size.width.toFloat()
        val height = layer.size.height.toFloat()
        val origin = committedTransform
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

    fun updateLive(canvasPan: Offset, zoom: Float, rotation: Float, bounded: Boolean = true) {
        val canvasSize = layerCoordinates.value?.size ?: return
        if (canvasSize.width == 0 || canvasSize.height == 0) return
        val next = transform().transformed(
            panX = canvasPan.x / canvasSize.width,
            panY = canvasPan.y / canvasSize.height,
            zoom = zoom,
            rotationDelta = rotation,
        )
        liveTransform = if (bounded) next.keptInMovableArea() else next
    }

    fun commitLive() {
        liveTransform?.let { live ->
            val committed = live.keptInMovableArea()
            liveTransform = committed
            currentCallbacks.onTransformCommit(stickerId, committed)
        }
    }

    fun toDeleteAreaPosition(position: Offset): Offset? {
        val body = bodyCoordinates.value ?: return null
        return deleteState.toAreaPosition(source = body, position = position)
    }

    fun hold(): Boolean {
        val layer = layerCoordinates.value ?: return false
        val movable = currentMovableArea() ?: return false
        return deleteState.hold(
            sticker = HeldSticker(id = stickerId, stickerKey = sticker.stickerKey),
            layer = layer,
            transform = transform(),
            movableArea = movable,
        )
    }

    fun cancelHold() {
        deleteState.release()
        liveTransform = liveTransform?.keptInMovableArea()
    }

    fun dragHeld(pan: Offset, pointer: Offset) {
        updateLive(canvasPan = pan, zoom = 1f, rotation = 0f, bounded = false)
        val layer = layerCoordinates.value ?: return
        if (deleteState.move(layer = layer, transform = transform(), pointer = pointer)) {
            hapticFeedback.performHapticFeedback(hapticFeedbackType = HapticFeedbackType.LongPress)
        }
    }

    fun endGesture(released: Boolean) {
        if (deleteState.drop(id = stickerId, released = released)) {
            // 상태에서 빠지기 전까지 한 프레임 다시 보이지 않도록 숨겨 둔다.
            deleted = true
            currentCallbacks.onDelete(stickerId)
            return
        }
        commitLive()
    }

    ScoopStickerSelectionFrame(
        selected = selected,
        handlesVisible = !isHeld,
        onDuplicateClick = { currentCallbacks.onDuplicateClick(stickerId) },
        modifier = modifier
            .stickerPlacement(
                side = { area -> transform().scale * area.width },
                center = { area ->
                    val current = transform()
                    Offset(x = current.centerX * area.width, y = current.centerY * area.height)
                },
            )
            .graphicsLayer {
                rotationZ = transform().rotationDegrees
                alpha = if (deleted || isHeld) 0f else 1f
            }
            .onPlaced { coordinates -> bodyCoordinates.value = coordinates }
            .then(
                other = if (interactive) {
                    Modifier.pointerInput(key1 = stickerId) {
                        detectStickerTransformGestures(
                            toDeleteAreaPosition = ::toDeleteAreaPosition,
                            onStart = { currentCallbacks.onGestureStart(stickerId) },
                            onTransform = { pan, zoom, rotation ->
                                updateLive(
                                    canvasPan = pan.rotate(degrees = transform().rotationDegrees),
                                    zoom = zoom,
                                    rotation = rotation,
                                )
                            },
                            onHold = ::hold,
                            onHeldDrag = ::dragHeld,
                            onHoldCancel = ::cancelHold,
                            onEnd = ::endGesture,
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
                            layer.localPositionOf(
                                sourceCoordinates = handle,
                                relativeToSource = position
                            )
                        }
                    },
                    center = {
                        val canvasSize = layerCoordinates.value?.size
                        val current = transform()
                        if (canvasSize == null) {
                            null
                        } else {
                            Offset(
                                x = current.centerX * canvasSize.width,
                                y = current.centerY * canvasSize.height
                            )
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

private const val AppearStartScale = 0.6f

private const val StickerHoldMillis = 200L

private enum class GesturePhase { Pressing, Released, Cancelled }

private fun PointerEvent.applyTransform(
    onTransform: (pan: Offset, zoom: Float, rotation: Float) -> Unit,
): GesturePhase {
    if (changes.any { change -> change.isConsumed }) return GesturePhase.Cancelled
    val zoom = calculateZoom()
    val rotation = calculateRotation()
    val pan = calculatePan()
    if (zoom != 1f || rotation != 0f || pan != Offset.Zero) {
        onTransform(pan, zoom, rotation)
    }
    changes.forEach { change -> if (change.positionChanged()) change.consume() }
    return if (changes.none { change -> change.pressed }) GesturePhase.Released else GesturePhase.Pressing
}

/** [onTransform]의 이동량은 이 요소의 로컬(회전된) 좌표 기준이고, [onHeldDrag]의 좌표는 삭제 영역 기준이다. */
private suspend fun PointerInputScope.detectStickerTransformGestures(
    toDeleteAreaPosition: (Offset) -> Offset?,
    onStart: () -> Unit,
    onTransform: (pan: Offset, zoom: Float, rotation: Float) -> Unit,
    onHold: () -> Boolean,
    onHeldDrag: (pan: Offset, pointer: Offset) -> Unit,
    onHoldCancel: () -> Unit,
    onEnd: (released: Boolean) -> Unit,
) {
    awaitEachGesture {
        val down = awaitFirstDown()
        down.consume()
        onStart()
        var phase = GesturePhase.Pressing
        // 단계 전환 등으로 입력이 취소되어도 그때까지의 변화를 커밋한다.
        try {
            val start = toDeleteAreaPosition(down.position)
            val leftHold = withTimeoutOrNull(timeMillis = StickerHoldMillis) {
                while (phase == GesturePhase.Pressing) {
                    val event = awaitPointerEvent()
                    phase = event.applyTransform(onTransform = onTransform)
                    val position = event.changes
                        .firstOrNull { change -> change.id == down.id }
                        ?.let { change -> toDeleteAreaPosition(change.position) }
                    val moved = start == null || position == null ||
                            (position - start).getDistance() > viewConfiguration.touchSlop
                    if (event.changes.size > 1 || moved) break
                }
                true
            }
            if (leftHold == null && onHold()) {
                while (phase == GesturePhase.Pressing) {
                    val event = awaitPointerEvent()
                    if (event.changes.size > 1) {
                        onHoldCancel()
                        phase = event.applyTransform(onTransform = onTransform)
                        break
                    }
                    val change = event.changes.firstOrNull { change -> change.id == down.id }
                    if (change == null || change.isConsumed) {
                        phase = GesturePhase.Cancelled
                    } else if (!change.pressed) {
                        phase = GesturePhase.Released
                    } else {
                        val current = toDeleteAreaPosition(change.position)
                        val previous = toDeleteAreaPosition(change.previousPosition)
                        if (current != null && previous != null && current != previous) {
                            onHeldDrag(current - previous, current)
                        }
                        change.consume()
                    }
                }
            }
            while (phase == GesturePhase.Pressing) {
                phase = awaitPointerEvent().applyTransform(onTransform = onTransform)
            }
        } finally {
            onEnd(phase == GesturePhase.Released)
        }
    }
}

/** 스티커가 회전·확대되어도 흔들리지 않도록 포인터 위치를 레이어 좌표로 옮겨 계산한다. */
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
                transform = StickerTransform(
                    centerX = 0.35f,
                    centerY = 0.35f,
                    scale = 0.3f,
                    rotationDegrees = -15f
                ),
            ),
            PlacedSticker(
                id = 1L,
                stickerKey = "Minimal_0",
                transform = StickerTransform(
                    centerX = 0.7f,
                    centerY = 0.65f,
                    scale = 0.25f,
                    rotationDegrees = 10f
                ),
            ),
        ),
        selectedStickerId = 1L,
        interactive = true,
        callbacks = StickerLayerCallbacks.None,
        deleteState = remember { StickerDeleteState() },
        movableArea = { null },
        modifier = Modifier
            .fillMaxSize()
            .background(color = ScoopColors.bgBase),
    )
}
