package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.shape.ScoopStroke
import com.hachiware.scoop.domain.edit.model.StickerTransform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** 캔버스 가장자리에서 안내선까지의 거리다. 스티커의 끝이 선에 닿으면 붙는다. */
private val EdgeInset = 20.dp

/** 스티커의 끝이 캔버스 가장자리에서 이 거리 안으로 들어오면 안내선이 나타난다. */
private val EdgeApproach = 30.dp

/** 붙은 자리에서 손가락이 이만큼 벗어나면 떨어진다. */
private val MagnetHold = 4.dp

private const val AlignmentTolerancePx = 0.5f
private const val GuideFadeInMillis = 150
private const val GuideColorMillis = 250
private const val MagnetReleaseMillis = 100

/** 한 축의 안내선 수다. */
private const val GuidesPerAxis = 3

/** [position]은 스티커 레이어 기준 픽셀이다. 세로선이면 x, 가로선이면 y다. */
internal data class AlignmentGuide(
    val position: Float,
    val aligned: Boolean,
)

/**
 * 한 축에서 스티커 중심을 캔버스 중앙과 가장자리 안내선에 붙인다.
 * 기준선에 닿는 순간 붙고, 손가락이 [hold]보다 멀어지면 떨어진다. 값은 모두 픽셀이다.
 */
private class AlignmentAxis(
    private val middle: Float,
    private val min: Float,
    private val max: Float,
    private val halfExtent: Float,
    private val inset: Float,
    private val approach: Float,
    private val hold: Float,
    start: Float,
) {
    private val targets = listOf(middle, min + inset + halfExtent, max - inset - halfExtent)
    private var pointer = start
    private var snapped =
        targets.firstOrNull { target -> abs(x = target - start) <= AlignmentTolerancePx }

    /** 붙었으면 기준선, 아니면 손가락을 따라간 중심이다. */
    val center: Float get() = snapped ?: pointer

    /** 직전 [move]에서 떨어졌으면, 붙어 있던 자리와 새 중심의 차이다. */
    var releasedBy = 0f
        private set

    /** 새로 붙었으면 true를 반환한다. [magnet]이 false면 붙지 않고, 붙어 있었으면 떨어진다. */
    fun move(delta: Float, magnet: Boolean): Boolean {
        val previous = pointer
        pointer += delta
        val next = if (!magnet) {
            null
        } else {
            snapped?.takeIf { target -> abs(x = pointer - target) <= hold }
                ?: targets.firstOrNull { target ->
                    target in minOf(a = previous, b = pointer)..maxOf(a = previous, b = pointer) &&
                            abs(x = pointer - target) <= hold
                }
        }
        val entered = next != null && next != snapped
        val left = snapped?.takeIf { target -> target != next }
        releasedBy = if (left == null) 0f else left - (next ?: pointer)
        snapped = next
        return entered
    }

    /** 순서는 중앙, 시작 가장자리, 끝 가장자리다. 보이지 않는 선은 null이다. */
    fun guides(): List<AlignmentGuide?> = listOf(
        AlignmentGuide(position = middle, aligned = true)
            .takeIf { abs(x = center - middle) <= AlignmentTolerancePx },
        edgeGuide(distance = center - halfExtent - min, position = min + inset),
        edgeGuide(distance = max - center - halfExtent, position = max - inset),
    )

    private fun edgeGuide(distance: Float, position: Float): AlignmentGuide? {
        val aligned = abs(x = distance - inset) <= AlignmentTolerancePx
        if (!aligned && distance !in inset..approach) return null
        return AlignmentGuide(position = position, aligned = aligned)
    }
}

internal data class AlignedMove(
    val center: Offset,
    val snapped: Boolean,
    /** magnet에서 떨어지며 건너뛴 거리다. */
    val released: Offset,
)

/** 끄는 동안의 magnet과 안내선을 맡는다. */
@Stable
internal class StickerAlignmentState(private val scope: CoroutineScope) {
    private val releaseOffset =
        Animatable(initialValue = Offset.Zero, typeConverter = Offset.VectorConverter)

    /** magnet에서 떨어진 스티커를 그릴 때 더하는 값이다. 0으로 줄며 손가락 위치를 따라잡는다. */
    val visualOffset: Offset get() = releaseOffset.value

    /** 세로선이다. */
    var xGuides by mutableStateOf<List<AlignmentGuide?>>(value = emptyList())
        private set

    /** 가로선이다. */
    var yGuides by mutableStateOf<List<AlignmentGuide?>>(value = emptyList())
        private set

    /** 안내선을 긋는 캔버스 영역이며 스티커 레이어 기준 픽셀이다. */
    var canvasBounds by mutableStateOf(value = Rect.Zero)
        private set

    /** [StickerDeleteArea] 안에서 스티커 레이어의 위치다. */
    var layerOrigin by mutableStateOf(value = Offset.Zero)

    private var xAxis: AlignmentAxis? = null
    private var yAxis: AlignmentAxis? = null

    /**
     * 정렬 기준은 회전한 스티커를 감싸는 사각형의 끝이다.
     * 위쪽 가장자리는 안내선이 가려지지 않도록 [topInset]만큼 내려 잡고, 중앙은 캔버스 전체의 중앙이다.
     */
    fun start(
        transform: StickerTransform,
        layer: IntSize,
        canvas: Rect,
        topInset: Int,
        density: Density,
    ) {
        canvasBounds = canvas
        val radians = transform.rotationDegrees * PI.toFloat() / 180f
        val halfExtent = transform.scale * layer.width / 2 *
                (abs(x = cos(x = radians)) + abs(x = sin(x = radians)))

        fun axis(middle: Float, min: Float, max: Float, start: Float) = with(receiver = density) {
            AlignmentAxis(
                middle = middle,
                min = min,
                max = max,
                halfExtent = halfExtent,
                inset = EdgeInset.toPx(),
                approach = EdgeApproach.toPx(),
                hold = MagnetHold.toPx(),
                start = start,
            )
        }

        xAxis = axis(
            middle = canvas.center.x,
            min = canvas.left,
            max = canvas.right,
            start = transform.centerX * layer.width,
        )
        yAxis = axis(
            middle = canvas.center.y,
            min = canvas.top + topInset,
            max = canvas.bottom,
            start = transform.centerY * layer.height,
        )
        updateGuides()
    }

    /** 손가락이 [delta]만큼 움직인 뒤의 중심을 반환한다. 시작하지 않았으면 null이다. */
    fun move(delta: Offset, magnet: Boolean): AlignedMove? {
        val x = xAxis ?: return null
        val y = yAxis ?: return null
        val snappedX = x.move(delta = delta.x, magnet = magnet)
        val snappedY = y.move(delta = delta.y, magnet = magnet)
        updateGuides()
        return AlignedMove(
            center = Offset(x = x.center, y = y.center),
            snapped = snappedX || snappedY,
            released = Offset(x = x.releasedBy, y = y.releasedBy),
        )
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
        xAxis = null
        yAxis = null
        updateGuides()
    }

    private fun updateGuides() {
        xGuides = xAxis?.guides().orEmpty()
        yGuides = yAxis?.guides().orEmpty()
    }
}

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
            layerOrigin = { state.layerOrigin },
            modifier = modifier,
        )
        AlignmentGuideLine(
            guide = { state.yGuides.getOrNull(index = index) },
            vertical = false,
            centerLine = index == 0,
            canvasBounds = { state.canvasBounds },
            layerOrigin = { state.layerOrigin },
            modifier = modifier,
        )
    }
}

/** 다가가는 선은 서서히 나타나고, 정렬된 선은 바로 보인다. 정렬 여부에 따른 색은 부드럽게 바뀐다. */
@Composable
private fun AlignmentGuideLine(
    guide: () -> AlignmentGuide?,
    vertical: Boolean,
    centerLine: Boolean,
    canvasBounds: () -> Rect,
    layerOrigin: () -> Offset,
    modifier: Modifier = Modifier,
) {
    val visible by remember { derivedStateOf { guide() != null } }
    val fadeIn = animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (visible) tween(durationMillis = GuideFadeInMillis) else snap(),
        label = "AlignmentGuideFadeIn",
    )
    // 중앙선은 정렬됐을 때만 나타나므로, 숨은 동안에도 정렬 색으로 두어 나타날 때 색이 바뀌지 않게 한다.
    val aligned by remember { derivedStateOf { guide()?.aligned ?: centerLine } }
    val color = animateColorAsState(
        targetValue = if (aligned) ScoopColors.brandDefault else ScoopColors.brandLowTemp,
        animationSpec = tween(durationMillis = GuideColorMillis),
        label = "AlignmentGuideColor",
    )

    Canvas(modifier = modifier) {
        val line = guide() ?: return@Canvas
        val bounds = canvasBounds()
        val position = line.position
        val origin = layerOrigin()
        translate(left = origin.x, top = origin.y) {
            drawLine(
                color = color.value,
                start = if (vertical) Offset(x = position, y = bounds.top) else Offset(x = bounds.left, y = position),
                end = if (vertical) Offset(x = position, y = bounds.bottom) else Offset(x = bounds.right, y = position),
                strokeWidth = ScoopStroke.stroke1.toPx(),
                alpha = if (line.aligned) 1f else fadeIn.value,
            )
        }
    }
}
