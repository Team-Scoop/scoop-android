package com.hachiware.scoop.feature.edit.impl.canvas

import androidx.compose.animation.Animatable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.shape.ScoopStroke
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.feature.edit.impl.sticker.StickerOutline
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/** 캔버스 가장자리에서 안내선까지의 거리다. 스티커의 끝이 선에 닿으면 붙는다. */
private val EdgeInset = 20.dp

/** 스티커의 끝이 캔버스 가장자리까지 이 거리부터 [EdgeInset]까지 다가가는 동안 안내선이 점점 진해진다. */
private val EdgeApproach = 30.dp

/** 붙은 자리에서 손가락이 이만큼 벗어나면 떨어진다. */
private val MagnetHold = 6.dp

/** 선을 가로지르는 속도가 초당 이 거리보다 빠르면 중앙에는 새로 붙지 않는다. */
private val CenterSnapMaxSpeed = 300.dp

private const val SpeedWindowMillis = 100

/** 빠르게 움직인 손가락이 이만큼 가만히 있으면 멈춘 것으로 본다. */
private const val SettleDelayMillis = 100L

private const val AlignmentTolerancePx = 0.5f
private const val GuideColorMillis = 250
private const val GuideFadeMillis = 200
private const val MagnetReleaseMillis = 100

private const val GuidesPerAxis = 3

/** [position]은 스티커 레이어 기준 픽셀이다. 세로선이면 x, 가로선이면 y다. [opacity]는 0~1이다. */
internal data class AlignmentGuide(
    val position: Float,
    val aligned: Boolean,
    val opacity: Float = 1f,
)

/**
 * 한 축에서 스티커 중심을 캔버스 중앙과 가장자리 안내선에 붙인다.
 * 기준선에 닿는 순간 붙고, 손가락이 [hold]보다 멀어지면 떨어진다. 값은 모두 픽셀이다.
 * [startExtent]와 [endExtent]는 중심에서 스티커의 양 끝까지의 거리다.
 */
private class AlignmentAxis(
    private val middle: Float,
    private val min: Float,
    private val max: Float,
    private val startExtent: Float,
    private val endExtent: Float,
    private val inset: Float,
    private val approach: Float,
    private val hold: Float,
    start: Float,
) {
    private val targets =
        listOf(elements = arrayOf(middle, min + inset + startExtent, max - inset - endExtent))
    private var pointer = start
    private var snapped =
        targets.firstOrNull { target -> abs(x = target - start) <= AlignmentTolerancePx }

    val center: Float get() = snapped ?: pointer

    /** 직전에 중심이 건너뛴 거리이며, 이전 중심에서 새 중심을 뺀 값이다. */
    var releasedBy = 0f
        private set

    /** 빠르게 움직이느라 붙지 못한 채 중앙 근처에 남아 있다. 느려지거나 멈추면 붙는다. */
    var missed = false
        private set

    /**
     * 새로 붙었으면 true를 반환한다. [magnet]이 false면 붙지 않고, 붙어 있었으면 떨어진다.
     * [fast]면 중앙에 새로 붙지 않는다. 가장자리에는 속도와 상관없이 붙는다.
     */
    fun move(delta: Float, magnet: Boolean, fast: Boolean): Boolean {
        val previous = pointer
        pointer += delta
        missed =
            magnet && abs(x = pointer - middle) <= hold && (missed || fast && snapped != middle)
        val held = snapped?.takeIf { target -> abs(x = pointer - target) <= hold }
        val next = when {
            !magnet -> null
            held != null -> held
            missed && !fast -> middle
            else -> targets.firstOrNull { target ->
                (!fast || target != middle) &&
                        target in minOf(a = previous, b = pointer)..maxOf(
                    a = previous,
                    b = pointer
                ) &&
                        abs(x = pointer - target) <= hold
            }
        }
        val entered = next != null && next != snapped
        val left = snapped?.takeIf { target -> target != next }
        releasedBy = when {
            left != null -> left - (next ?: pointer)
            // 지나가지 않고 늦게 붙으면 건너뛰는 거리가 보인다.
            entered && missed -> pointer - middle
            else -> 0f
        }
        if (next == middle) missed = false
        snapped = next
        return entered
    }

    /** 손가락이 멈췄을 때 호출한다. 놓쳤던 중앙에 붙었으면 true를 반환한다. */
    fun settle(): Boolean {
        releasedBy = 0f
        if (!missed) return false
        releasedBy = pointer - middle
        snapped = middle
        missed = false
        return true
    }

    /** 순서는 중앙, 시작 가장자리, 끝 가장자리다. 보이지 않는 선은 null이다. */
    fun guides(): List<AlignmentGuide?> = listOf(
        elements = arrayOf(
            AlignmentGuide(position = middle, aligned = true)
                .takeIf { abs(x = center - middle) <= AlignmentTolerancePx },
            edgeGuide(distance = center - startExtent - min, position = min + inset),
            edgeGuide(distance = max - center - endExtent, position = max - inset),
        ),
    )

    private fun edgeGuide(distance: Float, position: Float): AlignmentGuide? {
        val aligned = abs(x = distance - inset) <= AlignmentTolerancePx
        if (aligned) return AlignmentGuide(position = position, aligned = true)
        if (distance !in inset..approach) return null
        return AlignmentGuide(
            position = position,
            aligned = false,
            opacity = (approach - distance) / (approach - inset),
        )
    }
}

internal data class AlignedMove(
    val center: Offset,
    val snapped: Boolean,
    /** magnet에서 떨어지거나 늦게 붙으며 건너뛴 거리다. */
    val released: Offset,
)

@Stable
internal class StickerAlignmentState(private val scope: CoroutineScope) {
    private val releaseOffset =
        Animatable(initialValue = Offset.Zero, typeConverter = Offset.VectorConverter)

    /** magnet에서 떨어진 스티커를 그릴 때 더하는 값이다. 0으로 줄며 손가락 위치를 따라잡는다. */
    val visualOffset: Offset get() = releaseOffset.value

    var xGuides by mutableStateOf<List<AlignmentGuide?>>(value = emptyList())
        private set

    var yGuides by mutableStateOf<List<AlignmentGuide?>>(value = emptyList())
        private set

    /** 안내선을 긋는 캔버스 영역이며 스티커 레이어 기준 픽셀이다. */
    var canvasBounds by mutableStateOf(value = Rect.Zero)
        private set

    private var xAxis: AlignmentAxis? = null
    private var yAxis: AlignmentAxis? = null

    private val samples = ArrayDeque<Pair<Long, Offset>>()
    private var maxSpeed = 0f
    private var settleJob: Job? = null
    private var onSettle: (AlignedMove) -> Unit = {}

    /**
     * 정렬 기준은 회전한 상태에서 [outline]의 불투명 픽셀이 닿는 상하좌우 끝이다.
     * 중앙과 가장자리는 저장되는 영역인 [layer]를 기준으로 하고, 안내선은 [canvas] 전체에 긋는다.
     */
    fun start(
        transform: StickerTransform,
        layer: IntSize,
        canvas: Rect,
        outline: StickerOutline,
        density: Density,
        uptimeMillis: Long,
        onSettle: (AlignedMove) -> Unit,
    ) {
        this.onSettle = onSettle
        maxSpeed = with(receiver = density) { CenterSnapMaxSpeed.toPx() }
        samples.clear()
        samples.addLast(
            element = uptimeMillis to Offset(
                x = transform.centerX * layer.width,
                y = transform.centerY * layer.height,
            ),
        )
        canvasBounds = canvas
        val side = transform.scale * layer.width
        val opaque = outline.bounds(rotationDegrees = transform.rotationDegrees)

        fun axis(
            middle: Float,
            max: Float,
            startExtent: Float,
            endExtent: Float,
            start: Float,
        ) = with(receiver = density) {
            AlignmentAxis(
                middle = middle,
                min = 0f,
                max = max,
                startExtent = startExtent,
                endExtent = endExtent,
                inset = EdgeInset.toPx(),
                approach = EdgeApproach.toPx(),
                hold = MagnetHold.toPx(),
                start = start,
            )
        }

        xAxis = axis(
            middle = layer.width / 2f,
            max = layer.width.toFloat(),
            startExtent = -opaque.left * side,
            endExtent = opaque.right * side,
            start = transform.centerX * layer.width,
        )
        yAxis = axis(
            middle = layer.height / 2f,
            max = layer.height.toFloat(),
            startExtent = -opaque.top * side,
            endExtent = opaque.bottom * side,
            start = transform.centerY * layer.height,
        )
        updateGuides()
    }

    fun move(delta: Offset, magnet: Boolean, uptimeMillis: Long): AlignedMove? {
        val x = xAxis ?: return null
        val y = yAxis ?: return null
        settleJob?.cancel()
        val velocity = recentVelocity(delta = delta, uptimeMillis = uptimeMillis)
        val snappedX =
            x.move(delta = delta.x, magnet = magnet, fast = abs(x = velocity.x) > maxSpeed)
        val snappedY =
            y.move(delta = delta.y, magnet = magnet, fast = abs(x = velocity.y) > maxSpeed)
        updateGuides()
        // 멈추면 이벤트가 오지 않으므로, 놓친 중앙이 있으면 잠시 뒤에 다시 확인한다.
        if (x.missed || y.missed) {
            settleJob = scope.launch {
                delay(timeMillis = SettleDelayMillis)
                settle()
            }
        }
        return alignedMove(x = x, y = y, snapped = snappedX || snappedY)
    }

    private fun settle() {
        val x = xAxis ?: return
        val y = yAxis ?: return
        val snappedX = x.settle()
        val snappedY = y.settle()
        if (!snappedX && !snappedY) return
        updateGuides()
        onSettle(alignedMove(x = x, y = y, snapped = true))
    }

    private fun alignedMove(x: AlignmentAxis, y: AlignmentAxis, snapped: Boolean) = AlignedMove(
        center = Offset(x = x.center, y = y.center),
        snapped = snapped,
        released = Offset(x = x.releasedBy, y = y.releasedBy),
    )

    /** 최근 [SpeedWindowMillis] 동안의 평균 속도이며 단위는 초당 픽셀이다. */
    private fun recentVelocity(delta: Offset, uptimeMillis: Long): Offset {
        val position = samples.last().second + delta
        samples.addLast(element = uptimeMillis to position)
        // 한참 만에 움직였어도 직전 위치와는 비교할 수 있게 두 개는 남긴다.
        while (samples.size > 2 && uptimeMillis - samples.first().first > SpeedWindowMillis) {
            samples.removeFirst()
        }
        val (since, from) = samples.first()
        return (position - from) * (1000f / (uptimeMillis - since).coerceAtLeast(minimumValue = 1))
    }

    fun animateRelease(released: Offset) {
        if (released == Offset.Zero) return
        // 손가락 위치가 한 프레임 먼저 보이지 않도록 바로 실행한다.
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            releaseOffset.snapTo(targetValue = releaseOffset.value + released)
            releaseOffset.animateTo(
                targetValue = Offset.Zero,
                animationSpec = tween(durationMillis = MagnetReleaseMillis),
            )
        }
    }

    fun end() {
        settleJob?.cancel()
        xAxis = null
        yAxis = null
        updateGuides()
    }

    private fun updateGuides() {
        xGuides = xAxis?.guides().orEmpty()
        yGuides = yAxis?.guides().orEmpty()
    }
}

/** 스티커 레이어와 같은 자리에 둔다. 선은 레이어 밖의 캔버스까지 이어진다. */
@Composable
internal fun StickerAlignmentGuides(
    state: StickerAlignmentState,
    modifier: Modifier = Modifier,
) {
    repeat(times = GuidesPerAxis) { index ->
        AlignmentGuideLine(
            guide = { state.xGuides.getOrNull(index = index) },
            vertical = true,
            centerLine = index == 0,
            canvasBounds = { state.canvasBounds },
            modifier = modifier,
        )
        AlignmentGuideLine(
            guide = { state.yGuides.getOrNull(index = index) },
            vertical = false,
            centerLine = index == 0,
            canvasBounds = { state.canvasBounds },
            modifier = modifier,
        )
    }
}

/**
 * 접근 구간에서 나타난 선은 [AlignmentGuide.opacity]로 진하기를 정하고, 정렬되면 색이 부드럽게 바뀐다.
 * 접근 구간 없이 바로 정렬돼 나타나는 선은 정렬 색 그대로 서서히 나타난다. 중앙선은 사라질 때도 서서히 옅어진다.
 */
@Composable
private fun AlignmentGuideLine(
    guide: () -> AlignmentGuide?,
    vertical: Boolean,
    centerLine: Boolean,
    canvasBounds: () -> Rect,
    modifier: Modifier = Modifier,
) {
    // 중앙선은 정렬됐을 때만 있으므로, 숨은 동안에도 정렬 색으로 둔다.
    val color = remember { Animatable(initialValue = guideColor(aligned = centerLine)) }
    val fade = remember { Animatable(initialValue = 0f) }
    // 끄는 동안 선이 자주 나타나고 사라져도 리컴포지션이 일어나지 않도록 컴포지션 밖에서 관찰한다.
    LaunchedEffect(key1 = Unit) {
        var visible = false
        // 숨은 선은 null이다.
        snapshotFlow { guide()?.aligned }.collect { aligned ->
            val gradual = aligned ?: centerLine
            val targetColor = guideColor(aligned = gradual)
            if (visible == (aligned != null)) {
                this@LaunchedEffect.launch(start = CoroutineStart.UNDISPATCHED) {
                    color.animateTo(
                        targetValue = targetColor,
                        animationSpec = tween(durationMillis = GuideColorMillis),
                    )
                }
                return@collect
            }
            visible = aligned != null
            // 숨었다가 나타날 때는 색을 바꾸는 애니메이션 없이 그때의 색으로 시작한다.
            color.snapTo(targetValue = targetColor)
            val targetFade = if (visible) 1f else 0f
            if (gradual) {
                this@LaunchedEffect.launch(start = CoroutineStart.UNDISPATCHED) {
                    fade.animateTo(
                        targetValue = targetFade,
                        animationSpec = tween(durationMillis = GuideFadeMillis),
                    )
                }
            } else {
                fade.snapTo(targetValue = targetFade)
            }
        }
    }

    Canvas(modifier = modifier) {
        val line = guide()
        if (line == null && !centerLine) return@Canvas
        val alpha = fade.value * (line?.opacity ?: 1f)
        if (alpha == 0f) return@Canvas
        val bounds = canvasBounds()
        // 사라지는 동안의 중앙선은 안내선 정보가 없어 레이어의 중앙에 긋는다.
        val position = line?.position ?: if (vertical) size.width / 2f else size.height / 2f
        drawLine(
            color = color.value,
            start = if (vertical) Offset(
                x = position,
                y = bounds.top
            ) else Offset(x = bounds.left, y = position),
            end = if (vertical) Offset(
                x = position,
                y = bounds.bottom
            ) else Offset(x = bounds.right, y = position),
            strokeWidth = ScoopStroke.stroke2.toPx(),
            alpha = alpha,
        )
    }
}

private fun guideColor(aligned: Boolean): Color =
    if (aligned) ScoopColors.brandDefault else ScoopColors.brandLowTemp
