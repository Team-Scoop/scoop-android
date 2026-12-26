package com.hachiware.scoop.feature.intake.impl

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import com.hachiware.scoop.feature.intake.impl.contract.ObjectSelection
import com.hachiware.scoop.feature.intake.impl.contract.Prompt
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

// 그린 선과 테두리를 같은 개수의 점으로 다시 나눠 하나씩 짝짓는다.
private const val MorphPointCount = 256

// 탭한 자리에 두르는 원의 반지름(사진의 긴 변에 대한 비율).
private const val TapRadiusRatio = 0.02f
private const val TapPointCount = 32

/** 그린 선의 점 [from]이 같은 순번의 테두리 점 [to]로 움직인다. */
internal class LassoMorph(
    val from: List<ImagePoint>,
    val to: List<ImagePoint>,
)

/**
 * 조각이 여럿이면 선이 갈라져 각 조각을 두른다.
 *
 * 비율 좌표는 가로세로 길이가 달라, 거리는 사진의 픽셀 좌표에서 잰다.
 */
internal fun lassoMorphs(
    selection: ObjectSelection,
    imageWidth: Int,
    imageHeight: Int,
): List<LassoMorph> {
    fun List<ImagePoint>.toPixels() = map { Offset(x = it.x * imageWidth, y = it.y * imageHeight) }
    fun List<Offset>.toRatios() = map { ImagePoint(x = it.x / imageWidth, y = it.y / imageHeight) }

    val outline = selection.prompt.drawnPoints(imageWidth = imageWidth, imageHeight = imageHeight)
    // 칠한 선은 끝에서 시작점까지 되짚어 와, 그린 모양 그대로 닫는다.
    val closed = if (selection.prompt is Prompt.Paint) outline + outline.asReversed() else outline
    val from = resampleClosed(points = closed.toPixels(), count = MorphPointCount)
    return selection.contours.map { contour ->
        val to = resampleClosed(points = contour.toPixels(), count = MorphPointCount)
        LassoMorph(from = from.toRatios(), to = align(from = from, to = to).toRatios())
    }
}

/** 화면에 그릴 선. 탭은 누른 자리에 작은 원을 두른다. */
internal fun Prompt.drawnPoints(imageWidth: Int, imageHeight: Int): List<ImagePoint> {
    if (this !is Prompt.Tap) return points
    val radius = max(a = imageWidth, b = imageHeight) * TapRadiusRatio
    return List(size = TapPointCount + 1) { index ->
        val angle = 2 * PI * index / TapPointCount
        ImagePoint(
            x = point.x + (radius * cos(x = angle)).toFloat() / imageWidth,
            y = point.y + (radius * sin(x = angle)).toFloat() / imageHeight,
        )
    }
}

private fun resampleClosed(points: List<Offset>, count: Int): List<Offset> {
    val lengths = points.indices.map { (points[(it + 1) % points.size] - points[it]).getDistance() }
    val spacing = lengths.sum() / count
    var segment = 0
    var passed = 0f

    return List(size = count) { index ->
        val distance = spacing * index
        while (segment < points.lastIndex && passed + lengths[segment] < distance) {
            passed += lengths[segment]
            segment++
        }
        val length = lengths[segment]
        val fraction = if (length > 0f) {
            ((distance - passed) / length).coerceIn(minimumValue = 0f, maximumValue = 1f)
        } else {
            0f
        }
        lerp(start = points[segment], stop = points[(segment + 1) % points.size], fraction = fraction)
    }
}

/** 도는 방향을 [from]에 맞추고, 점들이 가장 적게 움직이도록 [to]의 시작점을 돌린다. */
private fun align(from: List<Offset>, to: List<Offset>): List<Offset> {
    val oriented = if (signedArea(points = from) * signedArea(points = to) < 0f) to.asReversed() else to
    val size = oriented.size
    val shift = oriented.indices.minBy { shift ->
        var total = 0f
        for (index in 0 until size) {
            total += (from[index] - oriented[(index + shift) % size]).getDistanceSquared()
        }
        total
    }
    return List(size = size) { oriented[(it + shift) % size] }
}

private fun signedArea(points: List<Offset>): Float {
    var total = 0f
    points.indices.forEach { index ->
        val current = points[index]
        val next = points[(index + 1) % points.size]
        total += current.x * next.y - next.x * current.y
    }
    return total / 2f
}
