package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.round

private const val RightAngle = 90f

/** 붙은 각도에서 손가락이 이만큼 더 돌면 떨어진다. */
private const val RotationHoldDegrees = 4f

private const val RotationToleranceDegrees = 0.1f
private const val RotationReleaseMillis = 100

internal data class SnappedRotation(
    /** 실제로 돌릴 각도다. 붙어 있는 동안에는 손가락이 돌아도 0이다. */
    val delta: Float,
    val snapped: Boolean,
    /** 떨어지면서 건너뛴 각도이며, 이전 각도에서 새 각도를 뺀 값이다. */
    val released: Float,
)

/** 위치 정렬처럼 90도의 배수에 닿는 순간 붙고, 손가락이 [RotationHoldDegrees]보다 더 돌면 떨어진다. */
internal class RotationMagnet {
    private var pointer = 0f
    private var rotation = 0f
    private var snapped: Float? = null

    fun start(rotationDegrees: Float) {
        pointer = rotationDegrees
        rotation = rotationDegrees
        snapped = nearestRightAngle(degrees = rotationDegrees)
            .takeIf { target -> abs(x = rotationDegrees - target) <= RotationToleranceDegrees }
    }

    fun rotate(delta: Float): SnappedRotation {
        val previous = pointer
        pointer += delta
        val held = snapped?.takeIf { target -> abs(x = pointer - target) <= RotationHoldDegrees }
        val next = held ?: nearestRightAngle(degrees = pointer).takeIf { target ->
            target in minOf(a = previous, b = pointer)..maxOf(a = previous, b = pointer) &&
                    abs(x = pointer - target) <= RotationHoldDegrees
        }
        val left = snapped?.takeIf { target -> target != next }
        val rotated = next ?: pointer
        val result = SnappedRotation(
            delta = rotated - rotation,
            snapped = next != null && next != snapped,
            released = if (left != null) left - rotated else 0f,
        )
        snapped = next
        rotation = rotated
        return result
    }

    private fun nearestRightAngle(degrees: Float): Float =
        round(x = degrees / RightAngle) * RightAngle
}

/** 사진과 스티커가 함께 쓰는 회전 정렬이다. 떨어질 때 건너뛴 각도는 [visualOffset]으로 부드럽게 따라잡는다. */
@Stable
internal class RotationSnapState(private val scope: CoroutineScope) {
    private val magnet = RotationMagnet()
    private val releaseOffset = Animatable(initialValue = 0f)

    /** 떨어진 직후에 그릴 때 더하는 각도다. 0으로 줄어든다. */
    val visualOffset: Float get() = releaseOffset.value

    fun start(rotationDegrees: Float) = magnet.start(rotationDegrees = rotationDegrees)

    fun rotate(delta: Float): SnappedRotation {
        val rotated = magnet.rotate(delta = delta)
        if (rotated.released != 0f) {
            // 건너뛴 각도가 한 프레임 먼저 보이지 않도록 바로 실행한다.
            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                releaseOffset.snapTo(targetValue = releaseOffset.value + rotated.released)
                releaseOffset.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = RotationReleaseMillis),
                )
            }
        }
        return rotated
    }
}

@Composable
internal fun rememberRotationSnapState(): RotationSnapState {
    val scope = rememberCoroutineScope()
    return remember { RotationSnapState(scope = scope) }
}
