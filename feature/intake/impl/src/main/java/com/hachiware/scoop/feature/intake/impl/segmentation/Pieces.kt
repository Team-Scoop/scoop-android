package com.hachiware.scoop.feature.intake.impl.segmentation

import com.hachiware.scoop.feature.intake.impl.contract.Prompt
import kotlin.math.max
import kotlin.math.min

// 사진 넓이에 대한 비율이 이보다 작은 조각은 잡티로 본다.
private const val MinPieceAreaRatio = 0.00005f

// 탭이 조각을 벗어났을 때 가장 가까운 조각을 찾는 범위(사진의 긴 변에 대한 비율).
private const val MaxTapDistanceRatio = 0.1f

// 두 조각의 간격이 큰 조각의 긴 변에 대해 이 비율 이하이면 한 스티커로 묶는다.
private const val GroupGapRatio = 0.15f

// 이 비율 이상이 올가미 안에 든 조각을 고른다.
private const val MinLassoCoverage = 0.5f

// 가장 큰 조각이 이 비율 이상이면 한 물체로 보고 다듬는다. 글자처럼 나뉜 스티커는 다듬으면
// 모델이 조각 사이의 배경까지 메운다.
private const val SingleObjectRatio = 0.5f

/**
 * 서로 이어지지 않은 조각들. 번호는 1부터이고 0은 배경이다.
 *
 * @property sizes 번호마다의 픽셀 수. 0번은 쓰지 않는다.
 * @property bounds 번호마다의 영역. 0번은 쓰지 않는다.
 */
internal class Pieces(
    val mask: Mask,
    val labels: IntArray,
    val sizes: List<Int>,
    val bounds: List<PixelRect>,
)

/** 잡티는 0번으로 돌린다. */
internal fun Mask.toPieces(): Pieces {
    val minSize = values.size * MinPieceAreaRatio
    val labels = IntArray(size = values.size)
    val queue = IntArray(size = values.size)
    val sizes = mutableListOf(0)
    val bounds = mutableListOf(PixelRect(left = 0, top = 0, right = 0, bottom = 0))
    for (start in values.indices) {
        if (labels[start] != 0 || values[start] < ObjectThreshold) continue
        val label = sizes.size
        val size = flood(start = start, queue = queue, onVisit = { labels[it] = label }) {
            labels[it] == 0 && values[it] >= ObjectThreshold
        }
        if (size < minSize) {
            // 다시 방문하지 않도록 음수로 표시해 두고 마지막에 지운다.
            for (index in 0 until size) labels[queue[index]] = -1
            continue
        }
        sizes.add(element = size)
        bounds.add(element = boundsOf(queue = queue, count = size))
    }
    for (index in labels.indices) if (labels[index] < 0) labels[index] = 0
    return Pieces(mask = this, labels = labels, sizes = sizes, bounds = bounds)
}

private fun Mask.boundsOf(queue: IntArray, count: Int): PixelRect {
    var left = width
    var top = height
    var right = 0
    var bottom = 0
    for (position in 0 until count) {
        val x = queue[position] % width
        val y = queue[position] / width
        left = min(a = left, b = x)
        top = min(a = top, b = y)
        right = max(a = right, b = x + 1)
        bottom = max(a = bottom, b = y + 1)
    }
    return PixelRect(left = left, top = top, right = right, bottom = bottom)
}

/** 가리킨 조각의 번호들. 탭은 가까이 모인 조각까지, 칠하기는 지나간 조각을, 올가미는 안에 든 조각을 고른다. */
internal fun Pieces.select(prompt: Prompt): Set<Int> = when (prompt) {
    is Prompt.Tap -> nearestTo(prompt = prompt)?.let { groupOf(label = it) }.orEmpty()
    is Prompt.Paint ->
        touchedBy(prompt = prompt).ifEmpty { setOfNotNull(element = nearestTo(prompt = prompt)) }

    is Prompt.Lasso -> insideOf(lasso = prompt)
}

internal fun Pieces.isSingleObject(selected: Set<Int>): Boolean {
    val selectedSizes = selected.map { sizes[it] }
    return selectedSizes.max() >= selectedSizes.sum() * SingleObjectRatio
}

/** 고른 조각을 모두 감싸는 가장 작은 사각형. */
internal fun Pieces.boundsOf(selected: Set<Int>): PixelRect {
    val rects = selected.map { bounds[it] }
    return PixelRect(
        left = rects.minOf { it.left },
        top = rects.minOf { it.top },
        right = rects.maxOf { it.right },
        bottom = rects.maxOf { it.bottom },
    )
}

/** 고른 조각과 그에 닿은 반투명한 경계만 남긴다. */
internal fun Pieces.toMask(selected: Set<Int>): Mask {
    val isSelected = BooleanArray(size = sizes.size) { it in selected }
    val width = mask.width
    return Mask(
        width = width,
        height = mask.height,
        values = FloatArray(size = labels.size) { index ->
            val x = index % width
            val isKept =
                isSelected[labels[index]] || mask.values[index] > 0f && labels[index] == 0 && (
                        x > 0 && isSelected[labels[index - 1]] ||
                                x < width - 1 && isSelected[labels[index + 1]] ||
                                index >= width && isSelected[labels[index - width]] ||
                                index < labels.size - width && isSelected[labels[index + width]]
                        )
            if (isKept) mask.values[index] else 0f
        },
    )
}

private fun Pieces.touchedBy(prompt: Prompt): Set<Int> =
    prompt.seeds(imageWidth = mask.width, imageHeight = mask.height)
        .mapTo(destination = mutableSetOf()) { labels[it.y * mask.width + it.x] } - 0

private fun Pieces.nearestTo(prompt: Prompt): Int? {
    val seed = prompt.seeds(imageWidth = mask.width, imageHeight = mask.height).first()
    val radius = (max(a = mask.width, b = mask.height) * MaxTapDistanceRatio).toInt()
    var nearest: Int? = null
    var nearestDistance = radius * radius + 1
    for (y in max(a = 0, b = seed.y - radius)..min(a = mask.height - 1, b = seed.y + radius)) {
        for (x in max(a = 0, b = seed.x - radius)..min(a = mask.width - 1, b = seed.x + radius)) {
            val label = labels[y * mask.width + x]
            if (label == 0) continue
            val distance = (x - seed.x) * (x - seed.x) + (y - seed.y) * (y - seed.y)
            if (distance < nearestDistance) {
                nearestDistance = distance
                nearest = label
            }
        }
    }
    return nearest
}

private fun Pieces.groupOf(label: Int): Set<Int> {
    val edges = mutableMapOf<Int, List<PixelPoint>>()
    val group = mutableSetOf(label)
    val pending = ArrayDeque(elements = listOf(element = label))
    while (pending.isNotEmpty()) {
        val current = pending.removeFirst()
        for (other in 1 until sizes.size) {
            if (other in group || !areNear(first = current, second = other, edges = edges)) continue
            group.add(element = other)
            pending.addLast(element = other)
        }
    }
    return group
}

/** @param edges 이미 구한 조각의 가장자리를 다시 쓰기 위한 저장소 */
private fun Pieces.areNear(
    first: Int,
    second: Int,
    edges: MutableMap<Int, List<PixelPoint>>,
): Boolean {
    val firstBounds = bounds[first]
    val secondBounds = bounds[second]
    val longSide = max(
        a = max(a = firstBounds.width, b = firstBounds.height),
        b = max(a = secondBounds.width, b = secondBounds.height),
    )
    val limit = longSide * GroupGapRatio
    // 영역이 멀면 픽셀까지 볼 필요가 없다. 가까우면 마주 보는 가장자리끼리만 비교한다.
    if (!firstBounds.isWithin(rect = secondBounds, distance = limit)) return false
    val secondEdge = edges.getOrPut(key = second) { edgeOf(label = second) }
        .filter { it.isWithin(rect = firstBounds, distance = limit) }
    if (secondEdge.isEmpty()) return false
    return edges.getOrPut(key = first) { edgeOf(label = first) }
        .filter { it.isWithin(rect = secondBounds, distance = limit) }
        .any { from ->
            secondEdge.any { to ->
                val x = from.x - to.x
                val y = from.y - to.y
                x * x + y * y <= limit * limit
            }
        }
}

private fun PixelRect.isWithin(rect: PixelRect, distance: Float): Boolean =
    right > rect.left - distance && left < rect.right + distance &&
            bottom > rect.top - distance && top < rect.bottom + distance

private fun PixelPoint.isWithin(rect: PixelRect, distance: Float): Boolean =
    x >= rect.left - distance && x < rect.right + distance &&
            y >= rect.top - distance && y < rect.bottom + distance

private fun Pieces.edgeOf(label: Int): List<PixelPoint> {
    val rect = bounds[label]
    val width = mask.width
    return (rect.top until rect.bottom).flatMap { y ->
        (rect.left until rect.right).mapNotNull { x ->
            val index = y * width + x
            val isEdge = labels[index] == label && (
                    x == rect.left || x == rect.right - 1 || y == rect.top || y == rect.bottom - 1 ||
                            labels[index - 1] != label || labels[index + 1] != label ||
                            labels[index - width] != label || labels[index + width] != label
                    )
            if (isEdge) PixelPoint(x = x, y = y) else null
        }
    }
}

private fun Pieces.insideOf(lasso: Prompt.Lasso): Set<Int> {
    val insideCounts = IntArray(size = sizes.size)
    lasso.forEachInsidePixel(imageWidth = mask.width, imageHeight = mask.height) { x, y ->
        insideCounts[labels[y * mask.width + x]]++
    }
    return (1 until sizes.size)
        .filterTo(destination = mutableSetOf()) { insideCounts[it] >= sizes[it] * MinLassoCoverage }
}
