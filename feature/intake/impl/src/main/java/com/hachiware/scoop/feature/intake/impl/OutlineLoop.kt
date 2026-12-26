package com.hachiware.scoop.feature.intake.impl

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import com.hachiware.scoop.feature.intake.impl.segmentation.PathPoint
import com.hachiware.scoop.feature.intake.impl.segmentation.convexHull
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

// 테두리는 칸 격자를 따라 계단 모양이므로 앞뒤 이만큼의 점과 평균을 낸다.
private const val ContourSmoothRadius = 4

// 물결의 기준 테두리를 나누는 점의 수와, 모서리를 둥글리려고 평균을 내는 앞뒤 점의 수.
private const val WaveBoundaryPointCount = 256
private const val WaveBoundarySmoothRadius = 10

// 물결의 한쪽 끝에서 다른 쪽 끝까지 테두리를 따라 도는 길이(한 바퀴에 대한 비율). 클수록 S자가 깊다.
private const val WaveHugLength = 0.3f

// 물결의 양 끝에서 이 구간은 테두리에 붙어 있다.
private const val WaveHugFraction = 0.1f

// 물결의 양 끝에서 이 구간에 걸쳐 객체 바깥에서 테두리로 들어온다.
private const val WaveTipFraction = 0.2f

/** 닫힌 선을 같은 간격의 점으로 나눈 것. 화면에서 시계 반대 방향으로 돌며 오른쪽 위에서 시작한다. */
internal class OutlineLoop(outline: List<Offset>, pointCount: Int) {
    val points: List<Offset>

    init {
        val resampled = resample(points = outline + outline.first(), count = pointCount)
            .dropLast(n = 1)
        val oriented =
            if (signedArea(points = resampled) > 0f) resampled.asReversed() else resampled
        val start = oriented.indices.maxBy { oriented[it].x - oriented[it].y }
        points = oriented.drop(n = start) + oriented.take(n = start)
    }
}

/** 닫힌 선의 점마다 있는 값을 [position]에서 읽는다. [position]은 첫 점에서 돈 바퀴 수이며 음수여도 된다. */
internal fun List<Offset>.atTurn(position: Float): Offset {
    val index = (position - floor(x = position)) * size
    val from = index.toInt()
    return lerp(
        start = this[from % size],
        stop = this[(from + 1) % size],
        fraction = index - from,
    )
}

/**
 * 객체를 가로지르는 물결의 기준 테두리.
 * 조각이 여럿이거나 오목해도 물결이 접히지 않도록 전체를 볼록하게 감싼다.
 * @param clearance 객체에서 이만큼 떨어지면 물결의 굵기와 번짐까지 보이지 않는 거리(px)
 */
internal class WaveBoundary(contours: List<List<Offset>>, private val clearance: Float) {
    private val points: List<Offset>
    private val outward: List<Offset>

    // 모서리를 둥글리면서 안쪽으로 들어온 가장 긴 거리.
    private val inset: Float

    init {
        val hull = contours.flatten()
            .map { PathPoint(x = it.x, y = it.y) }
            .convexHull()
            .map { Offset(x = it.x, y = it.y) }
        val even = OutlineLoop(outline = hull, pointCount = WaveBoundaryPointCount).points
        val rounded = smoothClosed(points = even, radius = WaveBoundarySmoothRadius)
        inset = even.indices.maxOf { (even[it] - rounded[it]).getDistance() }
        points = OutlineLoop(outline = rounded, pointCount = WaveBoundaryPointCount).points
        outward = outwardDirections(loop = points)
    }

    /**
     * 물결 위의 점.
     * 양 끝이 테두리를 따라가다 안쪽으로 꺾여 서로 만나므로 S자가 된다. 끝은 객체 바깥에 두어 보이지 않는다.
     * @param sweep 0이면 테두리의 시작점, 1이면 맞은편에 있다.
     * @param fraction 물결의 한쪽 끝이 0, 다른 쪽 끝이 1이다.
     * @param hidden 1이면 물결 전체가 객체 바깥에 있다.
     */
    fun wavePoint(sweep: Float, fraction: Float, hidden: Float): Offset {
        val tip = 1f - smoothStep(value = min(a = fraction, b = 1f - fraction) / WaveTipFraction)
        val distance = (inset + clearance) * max(a = tip, b = hidden)
        fun edgeAt(position: Float) =
            points.atTurn(position = position) + outward.atTurn(position = position) * distance
        return lerp(
            start = edgeAt(position = sweep / 2f + WaveHugLength * fraction),
            stop = edgeAt(position = -sweep / 2f + WaveHugLength * (1f - fraction)),
            fraction = smoothStep(
                value = (fraction - WaveHugFraction) / (1f - 2f * WaveHugFraction),
            ),
        )
    }
}

internal fun smoothStep(value: Float): Float {
    val clamped = value.coerceIn(minimumValue = 0f, maximumValue = 1f)
    return clamped * clamped * (3f - 2f * clamped)
}

internal fun smoothContour(points: List<Offset>): List<Offset> =
    smoothClosed(points = points, radius = ContourSmoothRadius)

private fun smoothClosed(points: List<Offset>, radius: Int): List<Offset> =
    points.indices.map { index ->
        var total = Offset.Zero
        for (shift in -radius..radius) {
            total += points[(index + shift).mod(other = points.size)]
        }
        total / (2 * radius + 1).toFloat()
    }

/** 열린 선을 [count]개의 같은 길이로 나눈다. 양 끝을 포함하므로 점은 하나 더 많다. */
internal fun resample(points: List<Offset>, count: Int): List<Offset> {
    val lengths = points.zipWithNext { from, to -> (to - from).getDistance() }
    val spacing = lengths.sum() / count
    var segment = 0
    var passed = 0f

    return List(size = count + 1) { index ->
        val distance = spacing * index
        while (segment < lengths.lastIndex && passed + lengths[segment] < distance) {
            passed += lengths[segment]
            segment++
        }
        val length = lengths[segment]
        val fraction = if (length > 0f) {
            ((distance - passed) / length).coerceIn(minimumValue = 0f, maximumValue = 1f)
        } else {
            0f
        }
        lerp(start = points[segment], stop = points[segment + 1], fraction = fraction)
    }
}

/** 닫힌 선 [loop]의 점마다 바깥쪽을 가리키는 길이 1의 방향. */
internal fun outwardDirections(loop: List<Offset>): List<Offset> {
    val turn = if (signedArea(points = loop) > 0f) 1f else -1f
    return loop.indices.map { index ->
        val along = loop[(index + 1) % loop.size] - loop[(index - 1).mod(other = loop.size)]
        val length = along.getDistance()
        if (length > 0f) Offset(x = along.y, y = -along.x) * (turn / length) else Offset.Zero
    }
}

/** 화면에서 시계 방향으로 돌면 양수다. */
internal fun signedArea(points: List<Offset>): Float {
    var total = 0f
    points.indices.forEach { index ->
        val current = points[index]
        val next = points[(index + 1) % points.size]
        total += current.x * next.y - next.x * current.y
    }
    return total / 2f
}
