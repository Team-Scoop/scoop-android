package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.PI
import kotlin.math.atan2

/** 스티커가 잡은 제스처다. 이동량과 포인터 좌표는 [StickerDeleteArea] 기준 픽셀이다. */
internal class StickerGesture(
    val stickerId: Long,
    val pointerId: PointerId,
    /** null이 아니면 모서리를 잡은 것이라, 한 손가락은 이 점을 중심으로 크기와 회전을 바꾼다. */
    val resizeCenter: (() -> Offset?)?,
    /** 한 손가락으로 누른 뒤 움직이지 않고 떼면 호출한다. */
    val onTap: (() -> Unit)?,
    /** `pivot`은 움직이기 전 손가락들의 가운데다. 모서리를 잡았으면 [resizeCenter]다. */
    val onTransform: (pan: Offset, zoom: Float, rotation: Float, pivot: Offset) -> Unit,
    /**
     * `overSlop`은 touch slop을 넘어서 움직인 만큼이다.
     * 시각은 손가락이 닿은 때와 끌기를 알아챈 때다. 끄는 속도를 재는 데 쓴다.
     */
    val onDragStart: (overSlop: Offset, downUptimeMillis: Long, uptimeMillis: Long) -> Boolean,
    val onDrag: (pan: Offset, pointer: Offset, uptimeMillis: Long) -> Unit,
    val onDragCancel: () -> Unit,
    val onEnd: (released: Boolean) -> Unit,
)

/** 손가락이 닿은 위치를 스티커가 제스처를 잡기 전에 알 수 있도록 Initial에서 기록한다. */
internal fun Modifier.recordDownPosition(state: StickerDeleteState): Modifier =
    pointerInput(key1 = state) {
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent(pass = PointerEventPass.Initial).changes
                    .firstOrNull { change -> change.changedToDown() }
                    ?.let { change -> state.onDown(position = change.position) }
            }
        }
    }

private enum class GesturePhase { Pressing, Released, Cancelled }

/**
 * 스티커를 잡은 뒤에 닿는 손가락은 화면 어디에 있든 같은 제스처로 받는다.
 * 스티커의 터치 영역은 캔버스에서 잘리므로, 자식보다 넓은 이 요소에서 감지한다.
 */
internal fun Modifier.stickerTransformGestures(state: StickerDeleteState): Modifier =
    pointerInput(key1 = state) {
        awaitPointerEventScope {
            while (true) {
                // 스티커가 먼저 잡을 수 있도록 Main에서 확인한다.
                val event = awaitPointerEvent(pass = PointerEventPass.Main)
                val gesture = state.gesture ?: continue
                var released = false
                try {
                    released = trackStickerGesture(
                        state = state,
                        gesture = gesture,
                        downEvent = event,
                    )
                } finally {
                    state.endGesture(gesture = gesture, released = released)
                }
            }
        }
    }

private suspend fun AwaitPointerEventScope.trackStickerGesture(
    state: StickerDeleteState,
    gesture: StickerGesture,
    downEvent: PointerEvent,
): Boolean {
    // 같은 이벤트에 다른 요소가 소비하지 않은 손가락이 함께 닿았으면 포함한다.
    val pointers = downEvent.changes
        .filter { change -> change.id == gesture.pointerId || change.changedToDown() }
        .mapTo(destination = mutableSetOf()) { change -> change.id }
    val down = downEvent.changes
        .firstOrNull { change -> change.id == gesture.pointerId }
        ?: return false
    val start = down.position
    var phase = GesturePhase.Pressing

    // 다른 요소가 반응하지 않도록 Initial에서 먼저 받아 소비한다.
    suspend fun AwaitPointerEventScope.awaitChanges(): List<PointerInputChange> {
        while (true) {
            val changes = awaitPointerEvent(pass = PointerEventPass.Initial).changes
            changes.forEach { change -> if (change.changedToDown()) pointers.add(element = change.id) }
            val tracked = changes.filter { change -> change.id in pointers }
            if (tracked.isNotEmpty()) return tracked
        }
    }

    fun apply(changes: List<PointerInputChange>): GesturePhase {
        // 단계 전환 등으로 스티커 쪽에서 제스처를 끝냈으면 더 반영하지 않는다.
        if (state.gesture !== gesture) return GesturePhase.Cancelled
        if (changes.any { change -> change.isConsumed }) return GesturePhase.Cancelled
        val event = PointerEvent(changes = changes)
        val zoom = event.calculateZoom()
        val rotation = event.calculateRotation()
        val pan = event.calculatePan()
        if (zoom != 1f || rotation != 0f || pan != Offset.Zero) {
            gesture.onTransform(pan, zoom, rotation, event.calculateCentroid(useCurrent = false))
        }
        changes.forEach { change ->
            change.consume()
            if (!change.pressed) pointers.remove(element = change.id)
        }
        return if (pointers.isEmpty()) GesturePhase.Released else GesturePhase.Pressing
    }

    val resizeCenter = gesture.resizeCenter
    if (resizeCenter != null) {
        // touch slop을 넘긴 뒤부터 반영한다. 두 번째 손가락이 닿으면 아래의 두 손가락 조작으로 넘어간다.
        var previous = start
        var moved = false
        while (phase == GesturePhase.Pressing && pointers.size == 1) {
            val changes = awaitChanges()
            if (changes.size > 1) {
                phase = apply(changes = changes)
                break
            }
            val change = changes.single()
            if (state.gesture !== gesture || change.isConsumed) {
                phase = GesturePhase.Cancelled
                break
            }
            moved = moved || (change.position - start).getDistance() > viewConfiguration.touchSlop
            if (!change.pressed) {
                phase = GesturePhase.Released
                if (!moved) gesture.onTap?.invoke()
            } else if (moved) {
                val center = resizeCenter()
                if (center != null) {
                    gesture.resize(
                        center = center,
                        from = previous - center,
                        to = change.position - center
                    )
                }
                previous = change.position
            }
            change.consume()
        }
    }

    // 탭하면서 생긴 미세한 움직임에 스티커가 밀리지 않도록, 한 손가락은 touch slop을 넘은 만큼만 반영한다.
    var overSlop: Offset? = null
    var draggedUptimeMillis = down.uptimeMillis
    while (resizeCenter == null && phase == GesturePhase.Pressing &&
        pointers.size == 1 && overSlop == null
    ) {
        val changes = awaitChanges()
        if (changes.size > 1) {
            phase = apply(changes = changes)
            break
        }
        val change = changes.single()
        if (state.gesture !== gesture || change.isConsumed) {
            phase = GesturePhase.Cancelled
            break
        }
        val moved = change.position - start
        val distance = moved.getDistance()
        val slop = viewConfiguration.touchSlop
        if (!change.pressed) {
            phase = GesturePhase.Released
            if (distance <= slop) gesture.onTap?.invoke()
        } else if (distance > slop) {
            overSlop = moved * (1f - slop / distance)
            draggedUptimeMillis = change.uptimeMillis
        }
        change.consume()
    }
    // 한 손가락으로 끌기 시작했을 때만 삭제 UI를 띄운다.
    if (overSlop != null && gesture.onDragStart(overSlop, down.uptimeMillis, draggedUptimeMillis)) {
        while (phase == GesturePhase.Pressing) {
            val changes = awaitChanges()
            if (changes.size > 1) {
                gesture.onDragCancel()
                phase = apply(changes = changes)
                break
            }
            val change = changes.single()
            if (state.gesture !== gesture || change.isConsumed) {
                phase = GesturePhase.Cancelled
            } else {
                if (!change.pressed) {
                    phase = GesturePhase.Released
                } else if (change.position != change.previousPosition) {
                    gesture.onDrag(
                        change.position - change.previousPosition,
                        change.position,
                        change.uptimeMillis,
                    )
                }
                change.consume()
            }
        }
    }
    while (phase == GesturePhase.Pressing) {
        phase = apply(changes = awaitChanges())
    }
    return phase == GesturePhase.Released
}

/** 중심에 너무 가까우면 배율이 튀므로 계산하지 않는다. */
private const val MinResizeDistancePx = 1f

private fun StickerGesture.resize(center: Offset, from: Offset, to: Offset) {
    val distance = from.getDistance()
    if (distance <= MinResizeDistancePx) return
    onTransform(
        Offset.Zero,
        to.getDistance() / distance,
        angleBetween(from = from, to = to),
        center
    )
}

private fun angleBetween(from: Offset, to: Offset): Float {
    val radians = atan2(y = to.y, x = to.x) - atan2(y = from.y, x = from.x)
    var degrees = radians * 180f / PI.toFloat()
    if (degrees > 180f) degrees -= 360f
    if (degrees < -180f) degrees += 360f
    return degrees
}
