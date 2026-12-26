package com.hachiware.scoop.feature.intake.demo.lab

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot

// 손떨림이 선 길이를 늘리지 않도록, 앞 점에서 이만큼 떨어진 점만 쓴다(사진의 긴 변에 대한 비율).
private const val MinPointGapRatio = 0.01f

// 끝점이 벌어진 정도. 닫힘 이하이면 올가미, 열림 이상이면 칠하기이고 그 사이는 애매하다.
private const val ClosedGapRatio = 0.2f
private const val OpenGapRatio = 0.4f

// 외곽 둘레보다 이만큼 길게 그렸으면 지그재그로 문질렀거나 여러 바퀴 돈 것이다.
private const val ScribbleLengthRatio = 1.5f

// 여러 바퀴 돌면 넓이도 바퀴 수만큼 쌓이지만, 지그재그는 서로 지워져 쌓이지 않는다.
private const val MinTurnAreaRatio = 0.6f

// 원은 1, 가로세로 1:10인 사각형은 약 0.26이다. 이보다 가늘면 직선이나 왕복한 선으로 본다.
private const val MinLassoRoundness = 0.15f

// 올가미로 보이던 선은 기준을 이만큼 더 벗어나야 칠하기로 바꿔, 그리는 동안 깜박이지 않게 한다.
private const val LassoKeepFactor = 1.15f

internal enum class DragShape(val label: String) {
    Lasso(label = "올가미"),
    Paint(label = "칠하기"),
}

/**
 * @property isAmbiguous 모양만으로 정하기 어려워 올가미로 둔 경우 true
 * @property gapRatio 시작점과 끝점의 거리 ÷ 선 길이
 * @property lengthRatio 끝점을 이어 닫은 선의 길이 ÷ 볼록 껍질의 둘레
 * @property areaRatio 둘러싼 넓이 ÷ 볼록 껍질의 넓이. 여러 바퀴 돌면 1보다 크다.
 * @property roundness 볼록 껍질이 원에 가까운 정도(0..1)
 */
internal data class DragJudgement(
    val shape: DragShape,
    val isAmbiguous: Boolean,
    val gapRatio: Float,
    val lengthRatio: Float,
    val areaRatio: Float,
    val roundness: Float,
)

/** 끌어서 그린 선과, 그 모양으로 정한 입력의 종류. */
internal data class DragPath(val points: List<PromptPoint>, val judgement: DragJudgement)

private data class PathPoint(val x: Float, val y: Float)

/**
 * 끈 모양을 보고 객체를 둘러싼 올가미인지, 객체 위를 문지른 칠하기인지 정한다.
 *
 * @param width [height]와의 비율만 쓰므로 사진이나 화면 중 어느 쪽의 크기여도 된다.
 * @param previous 같은 선을 그리는 동안 바로 전에 정한 종류
 */
internal fun judgeDrag(
    points: List<PromptPoint>,
    width: Int,
    height: Int,
    previous: DragShape? = null,
): DragJudgement {
    val path = points.map { PathPoint(x = it.x * width, y = it.y * height) }
        .thinOut(minGap = maxOf(a = width, b = height) * MinPointGapRatio)
    val hull = path.convexHull()
    val length = path.zipWithNext { from, to -> distance(from = from, to = to) }.sum()
    val gap = distance(from = path.first(), to = path.last())
    val hullLength = hull.closedLength()
    val hullArea = hull.enclosedArea()

    val gapRatio = if (length > 0f) gap / length else 1f
    val lengthRatio = if (hullLength > 0f) (length + gap) / hullLength else 1f
    val areaRatio = if (hullArea > 0f) path.enclosedArea() / hullArea else 0f
    val roundness =
        if (hullLength > 0f) (4 * PI * hullArea / (hullLength * hullLength)).toFloat() else 0f

    val factor = if (previous == DragShape.Lasso) LassoKeepFactor else 1f
    val isLong = lengthRatio >= ScribbleLengthRatio * factor
    val isPaint = roundness * factor < MinLassoRoundness ||
        gapRatio >= OpenGapRatio * factor ||
        (isLong && areaRatio * factor < lengthRatio * MinTurnAreaRatio)
    return DragJudgement(
        shape = if (isPaint) DragShape.Paint else DragShape.Lasso,
        isAmbiguous = !isPaint && (
            gapRatio > ClosedGapRatio ||
                lengthRatio >= ScribbleLengthRatio ||
                areaRatio < MinTurnAreaRatio
            ),
        gapRatio = gapRatio,
        lengthRatio = lengthRatio,
        areaRatio = areaRatio,
        roundness = roundness,
    )
}

/**
 * 올가미로 정한 선에서 객체를 찾지 못했을 때, 같은 선을 칠하기로 바꾼 입력.
 *
 * 지그재그로 칠하다 일찍 손을 떼면 올가미로 보일 수 있다.
 *
 * @return 올가미가 아니면 null
 */
internal fun Prompt.toPaintFallback(): Prompt.Paint? =
    (this as? Prompt.Lasso)?.let { Prompt.Paint(points = it.points) }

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
private fun List<PathPoint>.convexHull(): List<PathPoint> {
    val sorted = distinct().sortedWith(comparator = compareBy({ it.x }, { it.y }))
    if (sorted.size < 3) return sorted
    return sorted.hullSide() + sorted.asReversed().hullSide()
}

/** 볼록 껍질의 한쪽. 마지막 점은 반대쪽의 첫 점이므로 뺀다. */
private fun List<PathPoint>.hullSide(): List<PathPoint> {
    val side = mutableListOf<PathPoint>()
    for (point in this) {
        while (side.size >= 2 && turn(from = side[side.size - 2], via = side.last(), to = point) <= 0f) {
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
