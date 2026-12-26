package com.hachiware.scoop.feature.intake.impl.segmentation

import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import com.hachiware.scoop.feature.intake.impl.contract.Prompt
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot

// 손떨림이 선 길이를 늘리지 않도록, 앞 점에서 이만큼 떨어진 점만 쓴다(사진의 긴 변에 대한 비율).
private const val MinPointGapRatio = 0.01f

// 시작점과 끝점의 거리가 선 길이의 이 비율 이상이면 두른 것이 아니라 칠한 것이다.
private const val OpenGapRatio = 0.4f

// 둘러싼 넓이와 선 길이를 볼록 껍질과 견준 비율. 두르면 몇 바퀴를 돌아도 1에 가깝지만,
// 지그재그는 오간 넓이가 서로 지워져 작다. 오목한 객체를 따라 두른 선은 0.5 정도다.
private const val MinLassoFillRatio = 0.4f

// 원은 1, 가로세로 1:10인 사각형은 약 0.26이다. 이보다 가늘면 직선이나 왕복한 선으로 본다.
private const val MinLassoRoundness = 0.15f

internal data class PathPoint(val x: Float, val y: Float)

/**
 * 끌어서 그린 모양을 보고 객체를 둘러싼 올가미인지, 객체 위를 문지른 칠하기인지 정한다.
 *
 * 모양만으로 정하기 어려우면 올가미로 둔다.
 *
 * @param width [height]와의 비율만 쓰므로 사진이나 화면 중 어느 쪽의 크기여도 된다.
 */
internal fun dragPromptOf(points: List<ImagePoint>, width: Int, height: Int): Prompt {
    val path = points.map { PathPoint(x = it.x * width, y = it.y * height) }
        .thinOut(minGap = maxOf(a = width, b = height) * MinPointGapRatio)
    val hull = path.convexHull()
    val hullLength = hull.closedLength()
    val hullArea = hull.enclosedArea()
    // 한 점이나 직선이면 둘러싼 넓이가 없다.
    if (hullArea == 0f) return Prompt.Paint(points = points)

    val length = path.zipWithNext { from, to -> distance(from = from, to = to) }.sum()
    val gap = distance(from = path.first(), to = path.last())
    val fillRatio = (path.enclosedArea() / hullArea) / ((length + gap) / hullLength)
    val roundness = 4 * PI * hullArea / (hullLength * hullLength)
    val isPaint = roundness < MinLassoRoundness ||
            gap >= length * OpenGapRatio ||
            fillRatio < MinLassoFillRatio
    return if (isPaint) Prompt.Paint(points = points) else Prompt.Lasso(points = points)
}

/** 끝점은 간격과 관계없이 남긴다. */
private fun List<PathPoint>.thinOut(minGap: Float): List<PathPoint> {
    val kept = mutableListOf(first())
    for (point in this) {
        if (distance(from = kept.last(), to = point) >= minGap) kept.add(element = point)
    }
    if (kept.last() != last()) kept.add(element = last())
    return kept
}

/** 점들을 모두 감싸는 볼록한 다각형. */
internal fun List<PathPoint>.convexHull(): List<PathPoint> {
    val sorted = distinct().sortedWith(comparator = compareBy({ it.x }, { it.y }))
    if (sorted.size < 3) return sorted
    return sorted.hullSide() + sorted.asReversed().hullSide()
}

/** 볼록 껍질의 한쪽. 마지막 점은 반대쪽의 첫 점이므로 뺀다. */
private fun List<PathPoint>.hullSide(): List<PathPoint> {
    val side = mutableListOf<PathPoint>()
    for (point in this) {
        while (side.size >= 2 && turn(
                from = side[side.size - 2],
                via = side.last(),
                to = point
            ) <= 0f
        ) {
            side.removeAt(index = side.lastIndex)
        }
        side.add(element = point)
    }
    return side.dropLast(n = 1)
}

private fun turn(from: PathPoint, via: PathPoint, to: PathPoint): Float =
    (via.x - from.x) * (to.y - from.y) - (via.y - from.y) * (to.x - from.x)

private fun List<PathPoint>.closedLength(): Float =
    indices.fold(initial = 0f) { sum, index ->
        sum + distance(from = this[index], to = this[(index + 1) % size])
    }

private fun List<PathPoint>.enclosedArea(): Float =
    abs(
        x = indices.fold(initial = 0f) { sum, index ->
            val next = this[(index + 1) % size]
            sum + this[index].x * next.y - next.x * this[index].y
        },
    ) / 2f

private fun distance(from: PathPoint, to: PathPoint): Float =
    hypot(x = to.x - from.x, y = to.y - from.y)
