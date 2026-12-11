package com.hachiware.scoop.feature.edit.impl.component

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

private const val StickerHoldMillis = 200L

/** 스티커가 잡은 제스처다. 이동량과 포인터 좌표는 [StickerDeleteArea] 기준 픽셀이다. */
internal class StickerGesture(
    val stickerId: Long,
    val pointerId: PointerId,
    val onTransform: (pan: Offset, zoom: Float, rotation: Float) -> Unit,
    val onHold: () -> Boolean,
    val onHeldDrag: (pan: Offset, pointer: Offset) -> Unit,
    val onHoldCancel: () -> Unit,
    val onEnd: (released: Boolean) -> Unit,
)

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

/** 제스처에 속한 손가락을 모두 떼면 true, 입력이 취소되면 false를 반환한다. */
private suspend fun AwaitPointerEventScope.trackStickerGesture(
    state: StickerDeleteState,
    gesture: StickerGesture,
    downEvent: PointerEvent,
): Boolean {
    // 같은 이벤트에 다른 요소가 소비하지 않은 손가락이 함께 닿았으면 포함한다.
    val pointers = downEvent.changes
        .filter { change -> change.id == gesture.pointerId || change.changedToDown() }
        .mapTo(destination = mutableSetOf()) { change -> change.id }
    val start = downEvent.changes
        .firstOrNull { change -> change.id == gesture.pointerId }
        ?.position ?: return false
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
            gesture.onTransform(pan, zoom, rotation)
        }
        changes.forEach { change ->
            change.consume()
            if (!change.pressed) pointers.remove(element = change.id)
        }
        return if (pointers.isEmpty()) GesturePhase.Released else GesturePhase.Pressing
    }

    val leftHold = withTimeoutOrNull(timeMillis = StickerHoldMillis) {
        while (phase == GesturePhase.Pressing) {
            val changes = awaitChanges()
            phase = apply(changes = changes)
            val position = changes.firstOrNull { change -> change.id == gesture.pointerId }?.position
            val moved = position == null ||
                    (position - start).getDistance() > viewConfiguration.touchSlop
            if (pointers.size > 1 || moved) break
        }
        true
    }
    // 대기 중에 스티커 쪽에서 제스처를 끝냈으면 들지 않는다. 들면 내려놓을 주체가 없다.
    if (leftHold == null && state.gesture === gesture && pointers.size == 1 && gesture.onHold()) {
        while (phase == GesturePhase.Pressing) {
            val changes = awaitChanges()
            if (changes.size > 1) {
                gesture.onHoldCancel()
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
                    gesture.onHeldDrag(change.position - change.previousPosition, change.position)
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
