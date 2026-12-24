package com.hachiware.scoop.feature.edit.impl.canvas

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.center
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toOffset
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.domain.edit.model.EditDocument
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.feature.edit.impl.sticker.rememberStickerOutline
import com.hachiware.scoop.feature.edit.impl.sticker.rememberStickerPainter

internal data class StickerLayerCallbacks(
    val onGestureStart: (id: Long) -> Unit,
    val onTransformCommit: (id: Long, transform: StickerTransform, bringToFront: Boolean) -> Unit,
    val onPhotoTransformCommit: (transform: StickerTransform) -> Unit,
    /** 조작을 마친 스티커가 캔버스 밖으로 나가 있으면 한 번 호출한다. */
    val onOverflow: () -> Unit,
    val onDuplicateClick: (id: Long) -> Unit,
    val onDelete: (id: Long) -> Unit,
    val onCanvasTap: () -> Unit,
) {
    companion object {
        val None = StickerLayerCallbacks(
            onGestureStart = {},
            onTransformCommit = { _, _, _ -> },
            onPhotoTransformCommit = {},
            onOverflow = {},
            onDuplicateClick = {},
            onDelete = {},
            onCanvasTap = {},
        )
    }
}

/** 겹친 스티커 중 누른 자리에 있는 것을 찾고, 다른 스티커가 받은 터치를 넘겨받는 창구다. */
private class StickerTouchTarget(
    val contains: (position: Offset) -> Boolean,
    val beginGesture: (pointerId: PointerId, onTap: (() -> Unit)?) -> Unit,
)

/**
 * [photo]는 스티커와 안내선보다 아래에 놓이며, 좌표를 계산할 수 있도록 이 레이어의 배치 정보를 받는다.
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
    overflowState: CanvasOverflowState,
    backdropState: BackdropState,
    movableArea: () -> LayoutCoordinates?,
    modifier: Modifier = Modifier,
    photo: @Composable (layerCoordinates: LayoutCoordinatesHolder) -> Unit = {},
) {
    val currentCallbacks by rememberUpdatedState(newValue = callbacks)
    val layerCoordinates = remember { LayoutCoordinatesHolder() }
    val initialStickerIds = remember { stickers.map { sticker -> sticker.id }.toSet() }
    val currentSelectedStickerId by rememberUpdatedState(newValue = selectedStickerId)
    val touchTargets = remember { mutableMapOf<Long, StickerTouchTarget>() }
    val density = LocalDensity.current
    val tapCycle = remember(key1 = density, key2 = stickers) {
        StickerTapCycle(radiusPx = with(receiver = density) { StickerTapCycleRadius.toPx() })
    }

    fun continuedStickerId(touchedId: Long): Long? {
        val layer = layerCoordinates.value ?: return null
        return tapCycle.continuedId(
            position = deleteState.downPositionIn(layer = layer) ?: return null,
            touchedId = touchedId,
            selectedId = currentSelectedStickerId,
        )
    }

    val touchPriority = remember { StickerTouchPriority() }
    LaunchedEffect(key1 = selectedStickerId) {
        touchPriority.onSelectionChange(selectedId = selectedStickerId)
    }

    fun selectNextSticker() {
        val id = tapCycle.next()
        touchPriority.prefer(id = id, overlappedIds = tapCycle.order)
        currentCallbacks.onGestureStart(id)
    }

    /** 순환해서 고른 스티커가 누른 자리에 있으면, 맨 위 스티커가 받은 터치를 그 스티커에 넘긴다. */
    fun preferredTarget(touchedId: Long): StickerTouchTarget? {
        val layer = layerCoordinates.value ?: return null
        val position = deleteState.downPositionIn(layer = layer) ?: return null
        return touchPriority.preferredOver(
            touchedId = touchedId,
            selectedId = currentSelectedStickerId
        )
            ?.let { id -> touchTargets[id] }
            ?.takeIf { target -> target.contains(position) }
    }

    fun startTapCycle(touchedId: Long) {
        val layer = layerCoordinates.value ?: return
        val position = deleteState.downPositionIn(layer = layer) ?: return
        tapCycle.start(
            position = position,
            touchedId = touchedId,
            overlappedIds = stickers.asReversed()
                .map { sticker -> sticker.id }
                .filter { id -> touchTargets[id]?.contains(position) == true },
        )
    }

    // 같은 곳을 다시 눌렀으면 맨 위가 아니라 지금 고른 스티커가 제스처를 이어받고, 그대로 떼면 다음 스티커를 고른다.
    fun beginStickerGesture(touchedId: Long, pointerId: PointerId) {
        val continued = continuedStickerId(touchedId = touchedId)?.let { id -> touchTargets[id] }
        if (continued != null) {
            continued.beginGesture(pointerId, ::selectNextSticker)
            return
        }
        val preferred = preferredTarget(touchedId = touchedId)
        if (preferred != null) {
            // 끌지 않고 떼면 맨 위 스티커를 탭한 것으로 본다.
            preferred.beginGesture(pointerId) {
                startTapCycle(touchedId = touchedId)
                currentCallbacks.onGestureStart(touchedId)
            }
            return
        }
        startTapCycle(touchedId = touchedId)
        touchTargets[touchedId]?.beginGesture(pointerId, null)
    }

    Box(
        modifier = modifier.onPlaced { coordinates -> layerCoordinates.value = coordinates },
    ) {
        photo(layerCoordinates)
        if (interactive) {
            StickerAlignmentGuides(
                state = deleteState.alignment,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        alpha = 1f - deleteState.captureProgress.value
                        // 기본 방식은 반투명할 때 레이어 밖으로 이어진 선을 잘라 낸다.
                        compositingStrategy = CompositingStrategy.ModulateAlpha
                    },
            )
        }
        stickers.forEach { sticker ->
            key(sticker.id) {
                PlacedStickerItem(
                    sticker = sticker,
                    selected = interactive && sticker.id == selectedStickerId,
                    topmost = sticker.id == stickers.last().id,
                    interactive = interactive,
                    animateAppearance = sticker.id !in initialStickerIds,
                    layerCoordinates = layerCoordinates,
                    callbacks = callbacks,
                    deleteState = deleteState,
                    overflowState = overflowState,
                    backdropState = backdropState,
                    movableArea = movableArea,
                    touchTargets = touchTargets,
                    onBodyDown = { pointerId ->
                        beginStickerGesture(touchedId = sticker.id, pointerId = pointerId)
                    },
                    startTapCycle = { startTapCycle(touchedId = sticker.id) },
                    continueTapCycle = {
                        val continued = continuedStickerId(touchedId = sticker.id) != null
                        if (continued) selectNextSticker()
                        continued
                    },
                    modifier = Modifier.matchParentSize(),
                )
            }
        }
    }
}

/**
 * 끄는 동안에도 제자리에 그려 레이어를 유지한다. 삭제 위치에서만 [StickerDeleteArea]가 위에서 대신 그리므로 숨긴다.
 * 선택 테두리와 핸들은 다른 스티커에 가려지지 않도록 스티커와 나눠 모든 스티커 위에 둔다.
 */
@Composable
private fun PlacedStickerItem(
    sticker: PlacedSticker,
    selected: Boolean,
    topmost: Boolean,
    interactive: Boolean,
    animateAppearance: Boolean,
    layerCoordinates: LayoutCoordinatesHolder,
    callbacks: StickerLayerCallbacks,
    deleteState: StickerDeleteState,
    overflowState: CanvasOverflowState,
    backdropState: BackdropState,
    movableArea: () -> LayoutCoordinates?,
    touchTargets: MutableMap<Long, StickerTouchTarget>,
    onBodyDown: (pointerId: PointerId) -> Unit,
    startTapCycle: () -> Unit,
    continueTapCycle: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    val stickerId = sticker.id
    val committedTransform by rememberUpdatedState(newValue = sticker.transform)
    val currentCallbacks by rememberUpdatedState(newValue = callbacks)
    var liveTransform by remember { mutableStateOf<StickerTransform?>(value = null) }
    val transform = remember { { liveTransform ?: committedTransform } }
    val radiusScale = remember { { transform().scale / EditDocument.DefaultStickerScale } }
    val currentOnBodyDown by rememberUpdatedState(newValue = onBodyDown)
    val currentStartTapCycle by rememberUpdatedState(newValue = startTapCycle)
    val currentContinueTapCycle by rememberUpdatedState(newValue = continueTapCycle)
    val currentMovableArea by rememberUpdatedState(newValue = movableArea)
    val hapticFeedback = LocalHapticFeedback.current
    val rotationSnap = rememberRotationSnapState()
    val density = LocalDensity.current
    val outline by rememberStickerOutline(stickerKey = sticker.stickerKey)
    val painter = rememberStickerPainter(stickerKey = sticker.stickerKey) ?: return
    // Reducer가 삭제 요청을 항상 반영한다고 가정한다. 무시하는 분기가 생기면 숨김이 풀리지 않는다.
    var deleted by remember { mutableStateOf(value = false) }
    // 누르기만 했으면 끌기·확대·회전으로 보지 않는다.
    var manipulated by remember { mutableStateOf(value = false) }
    val currentTopmost by rememberUpdatedState(newValue = topmost)
    // 털어서 올린 뒤 바뀐 순서가 목록에 반영될 때까지 맨 위에 둔다.
    var raised by remember { mutableStateOf(value = false) }
    val shakeDetector = remember(key1 = density) {
        StickerShakeDetector(minSwingPx = with(receiver = density) { ShakeMinSwing.toPx() })
    }
    val isOverflowing by remember(key1 = density, key2 = overflowState) {
        derivedStateOf {
            outline.overflows(
                transform = transform(),
                area = overflowState.canvasSize,
                tolerancePx = with(receiver = density) { StickerOverflowTolerance.toPx() },
            )
        }
    }
    val isDragged by remember { derivedStateOf { deleteState.draggedSticker?.id == stickerId } }

    val appearScale =
        remember { Animatable(initialValue = if (animateAppearance) AppearStartScale else 1f) }

    var isPressed by remember { mutableStateOf(value = false) }
    val pressProgress = animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(durationMillis = PressTransitionMillis),
        label = "StickerPressProgress",
    )

    LaunchedEffect(key1 = sticker.transform) { liveTransform = null }
    LaunchedEffect(key1 = topmost) { if (topmost) raised = false }
    LaunchedEffect(key1 = Unit) {
        appearScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    fun StickerTransform.keptInMovableArea(): StickerTransform = keptInMovableArea(
        origin = committedTransform,
        layer = layerCoordinates.value,
        area = currentMovableArea(),
    )

    fun updateLive(canvasPan: Offset, zoom: Float, rotation: Float) {
        val canvasSize = layerCoordinates.value?.size ?: return
        if (canvasSize.width == 0 || canvasSize.height == 0) return
        val rotated = rotationSnap.rotate(delta = rotation)
        if (rotated.snapped) {
            hapticFeedback.performHapticFeedback(hapticFeedbackType = HapticFeedbackType.TextHandleMove)
        }
        val next = transform().transformed(
            panX = canvasPan.x / canvasSize.width,
            panY = canvasPan.y / canvasSize.height,
            zoom = zoom,
            rotationDelta = rotated.delta,
        )
        liveTransform = next.keptInMovableArea()
    }

    // 끄는 동안의 위치는 안내선에 붙을 수 있어, 손가락 이동량을 [StickerAlignmentState]에 넘겨 받는다.
    fun applyAligned(moved: AlignedMove) {
        val canvasSize = layerCoordinates.value?.size ?: return
        liveTransform = transform().copy(
            centerX = moved.center.x / canvasSize.width,
            centerY = moved.center.y / canvasSize.height,
        )
        if (moved.snapped) {
            hapticFeedback.performHapticFeedback(hapticFeedbackType = HapticFeedbackType.TextHandleMove)
        }
    }

    fun moveAligned(pan: Offset, uptimeMillis: Long): AlignedMove? {
        val moved = deleteState.alignment.move(
            delta = pan,
            // 삭제 위치에 있거나 터는 중에는 정렬에 붙지 않아 햅틱도 울리지 않는다.
            magnet = !deleteState.isOverTarget && !shakeDetector.isSwinging,
            uptimeMillis = uptimeMillis,
        ) ?: return null
        applyAligned(moved = moved)
        return moved
    }

    // 빠르게 움직이다 멈추면 손가락 이벤트 없이 중앙에 붙으므로, 끌기 그림도 여기서 갱신한다.
    fun settleAligned(moved: AlignedMove) {
        applyAligned(moved = moved)
        deleteState.alignment.animateRelease(released = moved.released)
        val layer = layerCoordinates.value ?: return
        deleteState.move(layer = layer, transform = transform())
    }

    fun commitLive() {
        liveTransform?.let { live ->
            val committed = live.keptInMovableArea()
            liveTransform = committed
            currentCallbacks.onTransformCommit(stickerId, committed, raised)
        }
    }

    fun startDrag(overSlop: Offset, downUptimeMillis: Long, uptimeMillis: Long): Boolean {
        manipulated = true
        shakeDetector.reset()
        // 첫 움직임이 크면 그것도 한 번 흔든 것이므로 함께 센다.
        shakeDetector.move(delta = overSlop, uptimeMillis = uptimeMillis)
        val layer = layerCoordinates.value ?: return false
        deleteState.alignment.start(
            transform = transform(),
            layer = layer.size,
            canvas = layer.boundsOf(area = currentMovableArea()),
            outline = outline,
            density = density,
            uptimeMillis = downUptimeMillis,
            onSettle = ::settleAligned,
        )
        moveAligned(pan = overSlop, uptimeMillis = uptimeMillis)
        return deleteState.startDrag(
            sticker = DraggedSticker(
                id = stickerId,
                painter = painter,
                pressProgress = { pressProgress.value },
                radiusScale = radiusScale,
            ),
            layer = layer,
            transform = transform(),
        )
    }

    fun cancelDrag() {
        deleteState.release()
        liveTransform = liveTransform?.keptInMovableArea()
    }

    fun detectShake(pan: Offset, uptimeMillis: Long) {
        if (deleteState.isOverTarget) {
            shakeDetector.reset()
            return
        }
        shakeDetector.move(delta = pan, uptimeMillis = uptimeMillis)
        if (raised || currentTopmost || !shakeDetector.isShaken) return
        raised = true
        hapticFeedback.performHapticFeedback(hapticFeedbackType = HapticFeedbackType.TextHandleMove)
    }

    fun drag(pan: Offset, pointer: Offset, uptimeMillis: Long) {
        // magnet을 끌지 정해야 하므로 삭제 위치인지부터 갱신한다.
        if (deleteState.updateTarget(pointer = pointer)) {
            hapticFeedback.performHapticFeedback(hapticFeedbackType = HapticFeedbackType.LongPress)
        }
        detectShake(pan = pan, uptimeMillis = uptimeMillis)
        moveAligned(pan = pan, uptimeMillis = uptimeMillis)?.let { moved ->
            deleteState.alignment.animateRelease(released = moved.released)
        }
        val layer = layerCoordinates.value ?: return
        deleteState.move(layer = layer, transform = transform())
    }

    fun endGesture(released: Boolean) {
        isPressed = false
        if (deleteState.drop(id = stickerId, released = released)) {
            // 상태에서 빠지기 전까지 한 프레임 다시 보이지 않도록 숨겨 둔다.
            deleted = true
            currentCallbacks.onDelete(stickerId)
            return
        }
        commitLive()
        if (released && manipulated && isOverflowing) currentCallbacks.onOverflow()
    }

    fun center(): Offset? {
        val layer = layerCoordinates.value ?: return null
        return deleteState.placementOf(layer = layer, transform = transform())?.center
    }

    // 누른 뒤의 이동·확대·회전은 [stickerTransformGestures]가 처리한다.
    fun beginGesture(
        pointerId: PointerId,
        resizeCenter: (() -> Offset?)? = null,
        onTap: (() -> Unit)? = null,
    ) {
        val claimed = deleteState.beginGesture(
            gesture = StickerGesture(
                stickerId = stickerId,
                pointerId = pointerId,
                resizeCenter = resizeCenter,
                onTap = onTap,
                onTransform = { pan, zoom, rotation, _ ->
                    if (pan != Offset.Zero || zoom != 1f || rotation != 0f) manipulated = true
                    updateLive(canvasPan = pan, zoom = zoom, rotation = rotation)
                },
                onDragStart = ::startDrag,
                onDrag = ::drag,
                onDragCancel = ::cancelDrag,
                onEnd = ::endGesture,
            ),
        )
        if (claimed) {
            isPressed = true
            manipulated = false
            rotationSnap.start(rotationDegrees = transform().rotationDegrees)
            currentCallbacks.onGestureStart(stickerId)
        }
    }

    suspend fun PointerInputScope.detectDown(onDown: (down: PointerInputChange) -> Unit) {
        awaitEachGesture {
            val down = awaitFirstDown()
            down.consume()
            onDown(down)
        }
    }

    DisposableEffect(key1 = stickerId) {
        touchTargets[stickerId] = StickerTouchTarget(
            contains = { position ->
                val area = layerCoordinates.value?.size
                area != null && transform().touchAreaContains(
                    position = position,
                    area = area,
                    insetPx = with(receiver = density) { StickerFrameInset.toPx() },
                )
            },
            beginGesture = { pointerId, onTap ->
                beginGesture(
                    pointerId = pointerId,
                    onTap = onTap
                )
            },
        )
        onDispose { touchTargets.remove(key = stickerId) }
    }

    DisposableEffect(key1 = stickerId, key2 = overflowState, key3 = density) {
        overflowState.register(id = stickerId, isOverflowing = { isOverflowing })
        onDispose { overflowState.unregister(id = stickerId) }
    }
    DisposableEffect(key1 = backdropState) {
        backdropState.registerSticker(id = stickerId) {
            val image = outline.image.takeUnless { deleted }
            image?.let {
                PlacedImage(
                    transform = transform(),
                    fitted = image.size * overflowState.canvasSize.width.toFloat(),
                    luminance = image.luminance,
                )
            }
        }
        onDispose { backdropState.unregisterSticker(id = stickerId) }
    }

    // 작은 스티커는 모서리 터치 영역이 가운데까지 덮으므로, 가운데를 누르면 크기 조절 대신 이동한다.
    fun PointerInputScope.isCenterDrag(down: PointerInputChange, corner: Offset): Boolean {
        val area = layerCoordinates.value?.size ?: return false
        val handleRadius = HandleSize.toPx() / 2
        return isInCenterDragArea(
            fromHandleCenter = down.position - size.center.toOffset(),
            corner = corner,
            handleOffsetPx = transform().scale * area.width / 2 + StickerFrameInset.toPx() - handleRadius,
            handleRadiusPx = handleRadius,
            maxRadiusPx = CenterDragMaxRadius.toPx(),
        )
    }

    // 보이지 않는 핸들이 가린 곳도 스티커를 탭한 것과 똑같이 다룬다.
    fun tapThroughHandle() {
        if (!currentContinueTapCycle()) currentStartTapCycle()
    }

    fun placedModifier(zIndex: () -> Float): Modifier = modifier
        // 다른 스티커를 끄는 동안에는 캔버스가 자르지 않으므로 여기서 대신 자른다.
        .clipToCanvas(
            bounds = {
                deleteState.alignment.canvasBounds.takeIf { deleteState.isActive && !isDragged }
            },
        )
        .stickerPlacement(
            side = { area -> transform().scale * area.width },
            center = { area ->
                val current = transform()
                val position =
                    Offset(x = current.centerX * area.width, y = current.centerY * area.height)
                if (isDragged) position + deleteState.alignment.visualOffset else position
            },
            zIndex = zIndex,
        )
        .graphicsLayer {
            rotationZ = transform().rotationDegrees + rotationSnap.visualOffset
            alpha = if (deleted || isDragged && deleteState.isCaptured) 0f else 1f
        }

    Box(
        modifier = placedModifier(zIndex = { if (raised) RaisedZIndex else 0f })
            .then(
                other = if (interactive) {
                    Modifier.pointerInput(key1 = stickerId) {
                        try {
                            detectDown { down -> currentOnBodyDown(down.id) }
                        } finally {
                            // 단계 전환 등으로 입력이 취소되어도 그때까지의 변화를 커밋한다.
                            deleteState.cancelGesture(stickerId = stickerId)
                        }
                    }
                } else {
                    Modifier
                },
            )
            .padding(all = StickerFrameInset),
    ) {
        Image(
            painter = painter,
            contentDescription = "캔버스 스티커",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = appearScale.value
                    scaleY = appearScale.value
                },
        )
    }
    if (selected) {
        StickerSelectionFrame(
            onDuplicateClick = { currentCallbacks.onDuplicateClick(stickerId) },
            pressProgress = { pressProgress.value },
            radiusScale = radiusScale,
            modifier = placedModifier(zIndex = { SelectionFrameZIndex }),
            duplicateHandleModifier = Modifier.pointerInput(key1 = stickerId) {
                detectDown { down ->
                    if (isCenterDrag(down = down, corner = Offset(x = -1f, y = -1f))) {
                        beginGesture(pointerId = down.id, onTap = ::tapThroughHandle)
                        return@detectDown
                    }
                    val onButton =
                        (down.position - size.center.toOffset()).getDistance() <= HandleSize.toPx() / 2
                    beginGesture(
                        pointerId = down.id,
                        resizeCenter = ::center,
                        onTap = {
                            // 거듭 탭하던 자리에 버튼의 보이지 않는 여백이 겹치면 복제하지 않고 다음 스티커를 고른다.
                            if (onButton || !currentContinueTapCycle()) {
                                currentCallbacks.onDuplicateClick(stickerId)
                            }
                        },
                    )
                }
            },
            resizeHandleModifier = { corner ->
                Modifier.pointerInput(key1 = stickerId) {
                    detectDown { down ->
                        val centerDrag = isCenterDrag(down = down, corner = corner)
                        beginGesture(
                            pointerId = down.id,
                            resizeCenter = if (centerDrag) null else ::center,
                            onTap = ::tapThroughHandle,
                        )
                    }
                }
            },
        )
    }
}

/** 선택한 스티커 가운데에서 모서리 터치 영역보다 먼저 끌리는 원의 최대 반지름이다. */
private val CenterDragMaxRadius = 24.dp

private const val RaisedZIndex = 1f
private const val SelectionFrameZIndex = 2f
private const val AppearStartScale = 0.6f
private const val PressTransitionMillis = 150

@Preview(name = "EditStickerLayer", showBackground = true, widthDp = 320, heightDp = 400)
@Composable
private fun EditStickerLayerPreview() {
    val overflowState = rememberCanvasOverflowState()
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
        deleteState = rememberStickerDeleteState(),
        overflowState = overflowState,
        backdropState = remember { BackdropState(overflowState = overflowState) },
        movableArea = { null },
        modifier = Modifier
            .fillMaxSize()
            .background(color = ScoopColors.bgBase),
    )
}
