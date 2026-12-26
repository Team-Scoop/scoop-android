package com.hachiware.scoop.feature.intake.demo.lab

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** 객체로 보는 최소 확신도. */
internal const val ObjectThreshold = 0.5f

// 경계가 계단처럼 보이지 않도록 이 구간의 확신도는 반투명하게 남긴다.
private const val EdgeStart = 0.4f
private const val EdgeEnd = 0.6f

// 객체를 가리키는 점은 가장자리에서 이만큼은 떨어져야 한다.
private const val MinInnerDepth = 3

/** 픽셀마다 객체일 확신도를 0..1로 담는다. */
internal class Mask(val width: Int, val height: Int, val values: FloatArray) {
    init {
        require(value = values.size == width * height) { "마스크 크기와 값의 개수가 다르다." }
    }
}

/** [right]와 [bottom]은 포함하지 않는다. */
internal data class PixelRect(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
    val area: Long get() = width.toLong() * height
}

internal data class PixelPoint(val x: Int, val y: Int)

internal fun opacityOf(confidence: Float): Float =
    ((confidence - EdgeStart) / (EdgeEnd - EdgeStart)).coerceIn(
        minimumValue = 0f,
        maximumValue = 1f
    )

/** 사방으로 긴 변의 [ratio]만큼 넓히고 이미지 안으로 자른다. */
internal fun PixelRect.expand(ratio: Float, imageWidth: Int, imageHeight: Int): PixelRect {
    val margin = (max(a = width, b = height) * ratio).roundToInt()
    return PixelRect(
        left = max(a = 0, b = left - margin),
        top = max(a = 0, b = top - margin),
        right = min(a = imageWidth, b = right + margin),
        bottom = min(a = imageHeight, b = bottom + margin),
    )
}

/** [rect]의 변에 닿아 잘렸을 수 있으면 true. 사진의 끝과 겹치는 변은 더 넓힐 수 없으므로 뺀다. */
internal fun PixelRect.isClippedBy(rect: PixelRect, imageWidth: Int, imageHeight: Int): Boolean =
    (left <= rect.left && rect.left > 0) ||
            (top <= rect.top && rect.top > 0) ||
            (right >= rect.right && rect.right < imageWidth) ||
            (bottom >= rect.bottom && rect.bottom < imageHeight)

/**
 * [seeds]와 이어진 조각만 남긴다. 어느 조각에도 닿지 않으면 가장 넓은 조각을 남긴다.
 *
 * 반투명한 경계까지 한 조각으로 다루어, 남긴 조각의 가장자리가 깎이지 않게 한다.
 */
internal fun Mask.keepSelected(seeds: List<PixelPoint>): Mask {
    val labels = IntArray(size = values.size)
    val queue = IntArray(size = values.size)
    var labelCount = 0
    var largestLabel = 0
    var largestSize = 0
    for (start in values.indices) {
        if (labels[start] != 0 || values[start] <= EdgeStart) continue
        labelCount++
        val size = flood(start = start, queue = queue, onVisit = { labels[it] = labelCount }) {
            labels[it] == 0 && values[it] > EdgeStart
        }
        if (size > largestSize) {
            largestSize = size
            largestLabel = labelCount
        }
    }
    val touched = seeds.mapTo(destination = mutableSetOf()) { labels[it.y * width + it.x] } - 0
    val kept = touched.ifEmpty { setOf(element = largestLabel) }
    return Mask(
        width = width,
        height = height,
        values = FloatArray(size = values.size) { if (labels[it] in kept && labels[it] != 0) values[it] else 0f },
    )
}

/**
 * 객체에 둘러싸인 구멍을 불투명하게 메운다. 가장자리로 트인 곳은 구멍으로 보지 않는다.
 *
 * @param maxAreaRatio 객체 넓이에 대한 비율이 이보다 큰 구멍은 남긴다.
 */
internal fun Mask.fillHoles(maxAreaRatio: Float): Mask {
    val maxHoleSize = values.count { it >= ObjectThreshold } * maxAreaRatio
    val visited = BooleanArray(size = values.size)
    val queue = IntArray(size = values.size)
    val filled = values.copyOf()
    for (start in values.indices) {
        if (visited[start] || values[start] >= ObjectThreshold) continue
        var isHole = true
        val size = flood(
            start = start,
            queue = queue,
            onVisit = {
                visited[it] = true
                val x = it % width
                val y = it / width
                if (x == 0 || y == 0 || x == width - 1 || y == height - 1) isHole = false
            },
        ) { !visited[it] && values[it] < ObjectThreshold }
        if (!isHole || size > maxHoleSize) continue
        for (index in 0 until size) filled[queue[index]] = 1f
        // 구멍을 두른 반투명한 띠도 메워, 채운 자리의 윤곽이 남지 않게 한다.
        spread(queue = queue, count = size, onVisit = { filled[it] = 1f }) {
            filled[it] in ObjectThreshold..<EdgeEnd
        }
    }
    return Mask(width = width, height = height, values = filled)
}

/** 객체를 감싸는 가장 작은 사각형. 객체가 없으면 null. */
internal fun Mask.objectBounds(): PixelRect? {
    var left = width
    var top = height
    var right = -1
    var bottom = -1
    for (y in 0 until height) {
        for (x in 0 until width) {
            if (values[y * width + x] < ObjectThreshold) continue
            if (x < left) left = x
            if (x > right) right = x
            if (y < top) top = y
            if (y > bottom) bottom = y
        }
    }
    return if (right < 0) {
        null
    } else {
        PixelRect(left = left, top = top, right = right + 1, bottom = bottom + 1)
    }
}

/** [rect] 크기의 마스크를 [width]x[height] 이미지의 제자리에 놓는다. */
internal fun Mask.placeAt(rect: PixelRect, width: Int, height: Int): Mask {
    val placed = FloatArray(size = width * height)
    for (y in 0 until this.height) {
        values.copyInto(
            destination = placed,
            destinationOffset = (rect.top + y) * width + rect.left,
            startIndex = y * this.width,
            endIndex = (y + 1) * this.width,
        )
    }
    return Mask(width = width, height = height, values = placed)
}

/** 두 마스크가 겹치는 정도(IoU). 둘 다 비어 있으면 1이다. */
internal fun Mask.overlapWith(other: Mask): Float {
    var intersection = 0
    var union = 0
    for (index in values.indices) {
        val isInThis = values[index] >= ObjectThreshold
        val isInOther = other.values[index] >= ObjectThreshold
        if (isInThis && isInOther) intersection++
        if (isInThis || isInOther) union++
    }
    return if (union == 0) 1f else intersection.toFloat() / union
}

/**
 * [start]와 상하좌우로 이어진 칸을 [queue] 앞쪽부터 채운다.
 *
 * @param onVisit [canVisit]이 다시 참이 되지 않도록 방문을 기록한다.
 * @return 채운 칸의 개수
 */
internal inline fun Mask.flood(
    start: Int,
    queue: IntArray,
    onVisit: (index: Int) -> Unit,
    canVisit: (index: Int) -> Boolean,
): Int {
    onVisit(start)
    queue[0] = start
    return spread(queue = queue, count = 1, onVisit = onVisit, canVisit = canVisit)
}

/** [queue] 앞쪽에 든 [count]개의 칸에서 이어 나간다. 나머지는 [flood]와 같다. */
internal inline fun Mask.spread(
    queue: IntArray,
    count: Int,
    onVisit: (index: Int) -> Unit,
    canVisit: (index: Int) -> Boolean,
): Int {
    var head = 0
    var tail = count
    while (head < tail) {
        val index = queue[head++]
        val x = index % width
        for (direction in 0 until 4) {
            val next = when (direction) {
                0 -> if (x > 0) index - 1 else -1
                1 -> if (x < width - 1) index + 1 else -1
                2 -> index - width
                else -> index + width
            }
            if (next !in values.indices || !canVisit(next)) continue
            onVisit(next)
            queue[tail++] = next
        }
    }
    return tail
}

/**
 * 영역을 [gridSize]x[gridSize]칸으로 나눠, 칸마다 객체의 가장자리에서 가장 먼 위치를 고른다.
 *
 * 모델에 객체의 위치를 알려 줄 때, 경계에 걸친 점을 넘기지 않기 위한 것이다.
 */
internal fun Mask.innerPoints(rect: PixelRect, gridSize: Int): List<PixelPoint> {
    val depths = depthsIn(rect = rect)
    val points = (0 until gridSize * gridSize).mapNotNull { cell ->
        deepestIn(
            depths = depths,
            rect = rect,
            columns = cell % gridSize * rect.width / gridSize until
                    (cell % gridSize + 1) * rect.width / gridSize,
            rows = cell / gridSize * rect.height / gridSize until
                    (cell / gridSize + 1) * rect.height / gridSize,
            minDepth = MinInnerDepth,
        )
    }
    // 가는 객체는 모든 칸에서 얕을 수 있다.
    return points.ifEmpty {
        listOfNotNull(
            element = deepestIn(
                depths = depths,
                rect = rect,
                columns = 0 until rect.width,
                rows = 0 until rect.height,
                minDepth = 1,
            ),
        )
    }
}

private fun deepestIn(
    depths: IntArray,
    rect: PixelRect,
    columns: IntRange,
    rows: IntRange,
    minDepth: Int,
): PixelPoint? {
    var deepest: PixelPoint? = null
    var depth = minDepth - 1
    for (y in rows) {
        for (x in columns) {
            if (depths[y * rect.width + x] <= depth) continue
            depth = depths[y * rect.width + x]
            deepest = PixelPoint(x = rect.left + x, y = rect.top + y)
        }
    }
    return deepest
}

/** [rect] 안의 픽셀마다 객체가 아닌 곳까지 상하좌우로 몇 칸 떨어졌는지 구한다. [rect] 밖은 객체가 아니다. */
private fun Mask.depthsIn(rect: PixelRect): IntArray {
    val depths = IntArray(size = rect.width * rect.height)
    for (index in depths.indices) {
        val x = index % rect.width
        val y = index / rect.width
        if (values[(rect.top + y) * width + rect.left + x] < ObjectThreshold) continue
        val before = if (x > 0) depths[index - 1] else 0
        val above = if (y > 0) depths[index - rect.width] else 0
        depths[index] = min(a = before, b = above) + 1
    }
    for (index in depths.indices.reversed()) {
        if (depths[index] == 0) continue
        val x = index % rect.width
        val after = if (x < rect.width - 1) depths[index + 1] else 0
        val below = if (index < depths.size - rect.width) depths[index + rect.width] else 0
        depths[index] = min(a = depths[index], b = min(a = after, b = below) + 1)
    }
    return depths
}
