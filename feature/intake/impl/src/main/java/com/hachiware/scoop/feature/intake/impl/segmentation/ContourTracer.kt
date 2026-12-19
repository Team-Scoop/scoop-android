package com.hachiware.scoop.feature.intake.impl.segmentation

// 가장 넓은 조각에 대한 넓이 비율이 이보다 작은 조각은 잡티로 보고 버린다.
private const val MinContourAreaRatio = 0.05f

// 진행 방향. 화면 좌표에서 오른쪽, 아래, 왼쪽, 위 순서라 1을 더하면 오른쪽으로 꺾는다.
private val StepX = intArrayOf(1, 0, -1, 0)
private val StepY = intArrayOf(0, 1, 0, -1)

/** 칸 단위 좌표. */
internal data class GridPoint(val x: Float, val y: Float)

private class Contour(val points: List<GridPoint>, val doubledArea: Long)

/**
 * 칸 격자에서 [isInside]인 영역의 바깥 테두리를 구한다. 구멍은 버린다.
 *
 * 테두리를 이루는 칸 변의 중점을 화면 기준 시계 방향으로 잇는다.
 *
 * @return 넓은 조각부터 정렬한 테두리
 */
internal fun traceContours(
    columns: Int,
    rows: Int,
    isInside: (x: Int, y: Int) -> Boolean,
): List<List<GridPoint>> {
    val filled = BooleanArray(size = columns * rows) { isInside(it % columns, it / columns) }
    fun isFilled(x: Int, y: Int) =
        x in 0 until columns && y in 0 until rows && filled[y * columns + x]

    // 꼭짓점마다 아직 지나지 않은 경계 변의 방향을 비트로 담는다. 객체는 진행 방향의 오른쪽에 있다.
    val vertexColumns = columns + 1
    val edges = IntArray(size = vertexColumns * (rows + 1))
    fun addEdge(x: Int, y: Int, direction: Int) {
        val vertex = y * vertexColumns + x
        edges[vertex] = edges[vertex] or (1 shl direction)
    }
    for (y in 0 until rows) {
        for (x in 0 until columns) {
            if (!isFilled(x = x, y = y)) continue
            if (!isFilled(x = x, y = y - 1)) addEdge(x = x, y = y, direction = 0)
            if (!isFilled(x = x + 1, y = y)) addEdge(x = x + 1, y = y, direction = 1)
            if (!isFilled(x = x, y = y + 1)) addEdge(x = x + 1, y = y + 1, direction = 2)
            if (!isFilled(x = x - 1, y = y)) addEdge(x = x, y = y + 1, direction = 3)
        }
    }

    val contours = mutableListOf<Contour>()
    for (start in edges.indices) {
        while (edges[start] != 0) {
            val contour = follow(edges = edges, vertexColumns = vertexColumns, start = start)
            // 시계 반대 방향으로 도는 경로는 구멍이다.
            if (contour.doubledArea > 0) contours.add(element = contour)
        }
    }

    val largest = contours.maxOfOrNull { it.doubledArea } ?: return emptyList()
    return contours
        .filter { it.doubledArea >= largest * MinContourAreaRatio }
        .sortedByDescending { it.doubledArea }
        .map { it.points }
}

/** [start]에서 출발해 돌아올 때까지 경계 변을 따라가며, 지난 변은 [edges]에서 지운다. */
private fun follow(edges: IntArray, vertexColumns: Int, start: Int): Contour {
    val first = edges[start].countTrailingZeroBits()
    var vertex = start
    var direction = first
    var doubledArea = 0L
    val points = mutableListOf<GridPoint>()

    do {
        edges[vertex] = edges[vertex] and (1 shl direction).inv()
        val x = vertex % vertexColumns
        val y = vertex / vertexColumns
        val nextX = x + StepX[direction]
        val nextY = y + StepY[direction]
        points.add(element = GridPoint(x = (x + nextX) / 2f, y = (y + nextY) / 2f))
        doubledArea += x.toLong() * nextY - nextX.toLong() * y
        vertex = nextY * vertexColumns + nextX

        // 대각선으로 맞닿은 꼭짓점에서는 오른쪽으로 먼저 꺾어 두 조각을 나눈다.
        val available = if (vertex == start) edges[vertex] or (1 shl first) else edges[vertex]
        val right = (direction + 1) % 4
        direction = when {
            available and (1 shl right) != 0 -> right
            available and (1 shl direction) != 0 -> direction
            else -> (direction + 3) % 4
        }
    } while (vertex != start || direction != first)

    return Contour(points = points, doubledArea = doubledArea)
}
