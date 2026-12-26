package com.hachiware.scoop.feature.intake.demo.lab

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

// 선을 이 간격(이미지 픽셀) 이하의 점으로 나눠 모델에 넘긴다.
private const val PointSpacing = 8f

// 올가미 안쪽을 이 개수의 칸으로 나눠, 어느 조각을 골랐는지 확인할 위치를 정한다.
private const val LassoSeedGridSize = 24

/** 사진 크기에 대한 0..1 비율 좌표. */
internal data class PromptPoint(val x: Float, val y: Float)

/** 사용자가 객체를 가리킨 입력 하나. */
internal sealed interface Prompt {
    val points: List<PromptPoint>

    data class Tap(val point: PromptPoint) : Prompt {
        override val points: List<PromptPoint> = listOf(element = point)
    }

    /** 객체 위를 문지른 선. */
    data class Paint(override val points: List<PromptPoint>) : Prompt

    /** 객체를 둘러싼 선. 끝점에서 시작점까지 직선으로 닫는다. */
    data class Lasso(override val points: List<PromptPoint>) : Prompt
}

/** 모델이 선으로 인식하도록 점 사이를 촘촘히 채운다. */
internal fun Prompt.densePoints(imageWidth: Int, imageHeight: Int): List<PromptPoint> {
    if (this is Prompt.Tap) return points
    val path = if (this is Prompt.Lasso) points + points.first() else points
    return path.zipWithNext().flatMap { (from, to) ->
        val length = hypot(
            x = (to.x - from.x) * imageWidth,
            y = (to.y - from.y) * imageHeight,
        )
        val steps = ceil(x = length / PointSpacing).toInt().coerceAtLeast(minimumValue = 1)
        List(size = steps) { step ->
            val fraction = step.toFloat() / steps
            PromptPoint(
                x = from.x + (to.x - from.x) * fraction,
                y = from.y + (to.y - from.y) * fraction,
            )
        }
    } + path.last()
}

/** 고른 조각에 닿아야 하는 위치. 올가미는 선이 아니라 안쪽을 가리킨다. */
internal fun Prompt.seeds(imageWidth: Int, imageHeight: Int): List<PixelPoint> {
    val seeds = if (this is Prompt.Lasso) {
        insidePoints()
    } else {
        densePoints(imageWidth = imageWidth, imageHeight = imageHeight)
    }
    return seeds.map { it.toPixel(imageWidth = imageWidth, imageHeight = imageHeight) }
}

private fun Prompt.Lasso.insidePoints(): List<PromptPoint> {
    val left = points.minOf { it.x }
    val top = points.minOf { it.y }
    val width = points.maxOf { it.x } - left
    val height = points.maxOf { it.y } - top
    return (0 until LassoSeedGridSize * LassoSeedGridSize)
        .map { cell ->
            PromptPoint(
                x = left + width * (cell % LassoSeedGridSize + 0.5f) / LassoSeedGridSize,
                y = top + height * (cell / LassoSeedGridSize + 0.5f) / LassoSeedGridSize,
            )
        }
        .filter { isInside(point = it) }
}

/** 올가미 안의 픽셀을 줄마다 테두리와 만나는 위치 사이로 채운다. */
internal inline fun Prompt.Lasso.forEachInsidePixel(
    imageWidth: Int,
    imageHeight: Int,
    onPixel: (x: Int, y: Int) -> Unit,
) {
    for (y in 0 until imageHeight) {
        val crossings = crossingsAt(y = (y + 0.5f) / imageHeight)
        for (pair in 0 until crossings.size / 2) {
            val start = ceil(x = crossings[pair * 2] * imageWidth - 0.5f).toInt()
            val end = ceil(x = crossings[pair * 2 + 1] * imageWidth - 0.5f).toInt()
            for (x in max(a = 0, b = start) until min(a = imageWidth, b = end)) onPixel(x, y)
        }
    }
}

/** 높이 [y]의 가로선이 테두리와 만나는 x좌표를 왼쪽부터 구한다. */
internal fun Prompt.Lasso.crossingsAt(y: Float): List<Float> =
    points.indices.mapNotNull { index ->
        val from = points[index]
        val to = points[(index + 1) % points.size]
        if ((from.y > y) == (to.y > y)) {
            null
        } else {
            from.x + (y - from.y) / (to.y - from.y) * (to.x - from.x)
        }
    }.sorted()

/** 점에서 오른쪽으로 그은 선이 테두리와 홀수 번 만나면 안쪽이다. */
private fun Prompt.Lasso.isInside(point: PromptPoint): Boolean =
    crossingsAt(y = point.y).count { it > point.x } % 2 == 1

private fun PromptPoint.toPixel(imageWidth: Int, imageHeight: Int): PixelPoint = PixelPoint(
    x = (x * imageWidth).toInt().coerceIn(minimumValue = 0, maximumValue = imageWidth - 1),
    y = (y * imageHeight).toInt().coerceIn(minimumValue = 0, maximumValue = imageHeight - 1),
)

/**
 * 탭하거나 칠한 위치를 모두 포함하도록 넓힌다. 1차 분할이 놓친 부분도 2차 분할에서 되찾을 수 있다.
 *
 * 올가미는 객체보다 넓게 그리므로 제외한다.
 */
internal fun PixelRect.include(
    prompt: Prompt,
    imageWidth: Int,
    imageHeight: Int,
): PixelRect {
    if (prompt is Prompt.Lasso) return this
    val points = prompt.points
    return PixelRect(
        left = min(a = left, b = floor(x = points.minOf { it.x } * imageWidth).toInt()),
        top = min(a = top, b = floor(x = points.minOf { it.y } * imageHeight).toInt()),
        right = max(a = right, b = ceil(x = points.maxOf { it.x } * imageWidth).toInt()),
        bottom = max(a = bottom, b = ceil(x = points.maxOf { it.y } * imageHeight).toInt()),
    )
}
