package com.hachiware.scoop.feature.intake.impl.segmentation

import kotlin.math.abs
import kotlin.math.cbrt
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

// 모서리만 둥근 사진을 투명 스티커로 보지 않도록, 투명한 넓이가 이 비율은 넘어야 한다.
private const val MinTransparentAreaRatio = 0.05f

// 이보다 옅은 픽셀은 눈에 보이지 않는 잡티로 본다(0..255).
private const val MinVisibleAlpha = 8

// 배경색은 긴 변을 이 정도로 줄여 구한다. 사진 압축으로 생긴 잡티를 고르게 한다.
private const val SampleSide = 1000

// 가장자리에서 짧은 변의 1/100 두께를 배경의 표본으로 쓴다.
private const val BorderDivisor = 100
private const val FitCount = 4
private const val FitPercentile = 0.6f
private const val MinFitDistance = 4f

// 가장자리의 이 비율 이상이 구한 배경색과 비슷해야 색으로 지울 수 있다.
private const val PlainBorderRatio = 0.95f
private const val PlainDistance = 6f

// 배경색과의 차이가 이보다 작고 가장자리에서 이어진 픽셀을 배경으로 지운다.
private const val ObjectDistance = 8f

// 배경색의 변화를 1, x, y, xy, x², y²의 합으로 나타낸다.
private const val TermCount = 6
private const val ChannelCount = 3

/** [Complex]는 색으로 지울 수 없는 사진이나 무늬다. */
internal enum class BackdropKind { Transparent, Solid, Gradient, Complex }

/** @property objects 배경을 뺀 나머지. 처음 읽을 때 계산하며, [BackdropKind.Complex]이면 읽을 수 없다. */
internal class Backdrop(val kind: BackdropKind, computeObjects: () -> Mask) {
    val objects: Mask by lazy(initializer = computeObjects)
}

/** @param pixels ARGB 픽셀 */
internal fun analyzeBackdrop(pixels: IntArray, width: Int, height: Int): Backdrop {
    val transparentCount = pixels.count { it ushr 24 < MinVisibleAlpha }
    if (transparentCount >= pixels.size * MinTransparentAreaRatio) {
        return Backdrop(kind = BackdropKind.Transparent) {
            // 원본의 투명도를 그대로 쓰므로 반투명한 픽셀도 객체로 남긴다.
            Mask(
                width = width,
                height = height,
                values = FloatArray(size = pixels.size) {
                    if (pixels[it] ushr 24 < MinVisibleAlpha) 0f else 1f
                },
            )
        }
    }

    val samples = sampleBorder(pixels = pixels, width = width, height = height)
    val solid = samples.fit(termCount = 1)
    val isSolid = samples.plainRatio(color = solid) >= PlainBorderRatio
    val color = if (isSolid) solid else samples.fit(termCount = TermCount)
    val kind = when {
        isSolid -> BackdropKind.Solid
        samples.plainRatio(color = color) >= PlainBorderRatio -> BackdropKind.Gradient
        else -> BackdropKind.Complex
    }
    if (kind == BackdropKind.Complex) {
        // 색으로 지우지 않으므로, 사진을 다루는 동안 픽셀을 붙잡아 두지 않는다.
        return Backdrop(kind = kind) { error(message = "색으로 지울 수 없는 배경이다.") }
    }
    return Backdrop(kind = kind) {
        eraseBackdrop(pixels = pixels, width = width, height = height, color = color)
    }
}

/**
 * 가장자리에서 이어진 배경만 지운다. 글자 속처럼 객체에 둘러싸인 곳은 배경색과 같아도 남긴다.
 */
private fun eraseBackdrop(
    pixels: IntArray,
    width: Int,
    height: Int,
    color: BackdropColor,
): Mask {
    val distances = FloatArray(size = pixels.size)
    val lab = FloatArray(size = ChannelCount)
    val expected = FloatArray(size = ChannelCount)
    for (y in 0 until height) {
        for (x in 0 until width) {
            val index = y * width + x
            val pixel = pixels[index]
            LabTable.convert(
                red = LabTable.linear[pixel shr 16 and 0xFF],
                green = LabTable.linear[pixel shr 8 and 0xFF],
                blue = LabTable.linear[pixel and 0xFF],
                destination = lab,
            )
            color.at(x = (x + 0.5f) / width, y = (y + 0.5f) / height, destination = expected)
            distances[index] = distance(from = lab, to = expected)
        }
    }

    val isOutside = floodFromBorder(width = width, height = height) {
        distances[it] < ObjectDistance
    }
    // 경계에 닿은 픽셀만 색 차이에 따라 반투명하게 하고, 배경의 잡티는 완전히 지운다.
    val values = FloatArray(size = pixels.size) { index ->
        val x = index % width
        val isOnEdge = (x > 0 && isOutside[index - 1] != isOutside[index]) ||
                (x < width - 1 && isOutside[index + 1] != isOutside[index]) ||
                (index >= width && isOutside[index - width] != isOutside[index]) ||
                (index < pixels.size - width && isOutside[index + width] != isOutside[index])
        val confidence = distances[index] / (ObjectDistance * 2)
        when {
            !isOnEdge -> if (isOutside[index]) 0f else 1f
            isOutside[index] -> confidence
            else -> confidence.coerceIn(minimumValue = ObjectThreshold, maximumValue = 1f)
        }
    }
    return Mask(width = width, height = height, values = values)
}

private inline fun floodFromBorder(
    width: Int,
    height: Int,
    isBackdrop: (index: Int) -> Boolean,
): BooleanArray {
    val isVisited = BooleanArray(size = width * height)
    val queue = IntArray(size = width * height)
    var tail = 0
    for (index in isVisited.indices) {
        val x = index % width
        val y = index / width
        val isOnBorder = x == 0 || y == 0 || x == width - 1 || y == height - 1
        if (!isOnBorder || !isBackdrop(index)) continue
        isVisited[index] = true
        queue[tail++] = index
    }
    var head = 0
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
            if (next !in isVisited.indices || isVisited[next] || !isBackdrop(next)) continue
            isVisited[next] = true
            queue[tail++] = next
        }
    }
    return isVisited
}

/** 위치마다의 배경색(Lab). 단색이면 첫 항만 쓴다. */
private class BackdropColor(private val coefficients: Array<DoubleArray>) {
    /** @param x 사진 크기에 대한 0..1 비율 */
    fun at(x: Float, y: Float, destination: FloatArray) {
        val u = x - 0.5f
        val v = y - 0.5f
        for (channel in 0 until ChannelCount) {
            val c = coefficients[channel]
            destination[channel] =
                (c[0] + c[1] * u + c[2] * v + c[3] * u * v + c[4] * u * u + c[5] * v * v).toFloat()
        }
    }
}

/** 가장자리에서 뽑은 점들의 위치와 Lab 색. */
private class BorderSamples(val xs: FloatArray, val ys: FloatArray, val labs: Array<FloatArray>) {
    /** 가장자리에 걸친 객체가 배경색을 흐리지 않도록, 많이 벗어난 점을 빼고 다시 구한다. */
    fun fit(termCount: Int): BackdropColor {
        var color = solve(isUsed = BooleanArray(size = xs.size) { true }, termCount = termCount)
        repeat(times = FitCount - 1) {
            val distances = distancesTo(color = color)
            val limit = max(
                a = MinFitDistance,
                b = distances.sortedArray()[((distances.size - 1) * FitPercentile).toInt()],
            )
            color = solve(
                isUsed = BooleanArray(size = xs.size) { distances[it] <= limit },
                termCount = termCount,
            )
        }
        return color
    }

    fun plainRatio(color: BackdropColor): Float =
        distancesTo(color = color).count { it < PlainDistance }.toFloat() / xs.size

    private fun distancesTo(color: BackdropColor): FloatArray {
        val expected = FloatArray(size = ChannelCount)
        return FloatArray(size = xs.size) {
            color.at(x = xs[it], y = ys[it], destination = expected)
            distance(from = labs[it], to = expected)
        }
    }

    private fun solve(isUsed: BooleanArray, termCount: Int): BackdropColor {
        val used = isUsed.indices.filter { isUsed[it] }
        val coefficients = Array(size = ChannelCount) { DoubleArray(size = TermCount) }
        if (termCount == 1) {
            // 평균은 가장자리에 걸친 객체에 끌려가므로 가운데 값을 쓴다.
            for (channel in 0 until ChannelCount) {
                val values = FloatArray(size = used.size) { labs[used[it]][channel] }
                values.sort()
                coefficients[channel][0] = values[values.size / 2].toDouble()
            }
            return BackdropColor(coefficients = coefficients)
        }

        // 최소제곱법: 왼쪽 6칸은 항끼리의 곱, 오른쪽 3칸은 항과 색의 곱을 모은 연립방정식이다.
        val rows = Array(size = TermCount) { DoubleArray(size = TermCount + ChannelCount) }
        val terms = DoubleArray(size = TermCount)
        for (sample in used) {
            val u = xs[sample] - 0.5
            val v = ys[sample] - 0.5
            terms[0] = 1.0
            terms[1] = u
            terms[2] = v
            terms[3] = u * v
            terms[4] = u * u
            terms[5] = v * v
            for (row in 0 until TermCount) {
                for (column in 0 until TermCount) {
                    rows[row][column] += terms[row] * terms[column]
                }
                for (channel in 0 until ChannelCount) {
                    rows[row][TermCount + channel] += terms[row] * labs[sample][channel]
                }
            }
        }
        eliminate(rows = rows)
        for (channel in 0 until ChannelCount) {
            for (term in 0 until TermCount) {
                coefficients[channel][term] = rows[term][TermCount + channel]
            }
        }
        return BackdropColor(coefficients = coefficients)
    }
}

/** 가우스 소거로 왼쪽을 단위행렬로 만들어, 오른쪽에 해를 남긴다. */
private fun eliminate(rows: Array<DoubleArray>) {
    for (pivot in rows.indices) {
        // 표본이 한쪽에 몰려 풀 수 없는 항은 0에 가깝게 둔다.
        rows[pivot][pivot] += 1e-6
        val best = (pivot until rows.size).maxBy { abs(x = rows[it][pivot]) }
        rows[pivot] = rows[best].also { rows[best] = rows[pivot] }
        val divisor = rows[pivot][pivot]
        for (column in rows[pivot].indices) rows[pivot][column] /= divisor
        for (row in rows.indices) {
            if (row == pivot) continue
            val factor = rows[row][pivot]
            for (column in rows[row].indices) rows[row][column] -= factor * rows[pivot][column]
        }
    }
}

private fun sampleBorder(pixels: IntArray, width: Int, height: Int): BorderSamples {
    val block = max(a = 1, b = max(a = width, b = height) / SampleSide)
    val columns = max(a = 1, b = width / block)
    val rows = max(a = 1, b = height / block)
    val border = max(a = 2, b = min(a = columns, b = rows) / BorderDivisor)
    val cells = (0 until columns * rows).filter { cell ->
        val column = cell % columns
        val row = cell / columns
        column < border || row < border || column >= columns - border || row >= rows - border
    }
    return BorderSamples(
        xs = FloatArray(size = cells.size) { (cells[it] % columns + 0.5f) / columns },
        ys = FloatArray(size = cells.size) { (cells[it] / columns + 0.5f) / rows },
        labs = Array(size = cells.size) {
            blockLab(
                pixels = pixels,
                width = width,
                left = cells[it] % columns * block,
                top = cells[it] / columns * block,
                block = min(a = block, b = min(a = width, b = height)),
            )
        },
    )
}

private fun blockLab(pixels: IntArray, width: Int, left: Int, top: Int, block: Int): FloatArray {
    var red = 0f
    var green = 0f
    var blue = 0f
    for (y in top until top + block) {
        for (x in left until left + block) {
            val pixel = pixels[y * width + x]
            red += LabTable.linear[pixel shr 16 and 0xFF]
            green += LabTable.linear[pixel shr 8 and 0xFF]
            blue += LabTable.linear[pixel and 0xFF]
        }
    }
    val count = block * block
    return FloatArray(size = ChannelCount).also {
        LabTable.convert(
            red = red / count,
            green = green / count,
            blue = blue / count,
            destination = it,
        )
    }
}

private fun distance(from: FloatArray, to: FloatArray): Float {
    val lightness = from[0] - to[0]
    val a = from[1] - to[1]
    val b = from[2] - to[2]
    return sqrt(x = lightness * lightness + a * a + b * b)
}

/** 사람 눈에 비슷한 색일수록 가깝게 놓이는 Lab으로 바꾼다. 픽셀이 많아 거듭제곱은 미리 계산해 둔다. */
private object LabTable {
    private const val RootSize = 4096

    /** 0..255의 sRGB 값에 대한 빛의 세기(0..1). */
    val linear = FloatArray(size = 256) {
        val value = it / 255f
        if (value <= 0.04045f) value / 12.92f else ((value + 0.055f) / 1.055f).pow(x = 2.4f)
    }
    private val roots = FloatArray(size = RootSize + 1) {
        val value = it.toFloat() / RootSize
        if (value > 0.008856f) cbrt(x = value) else 7.787f * value + 16f / 116f
    }

    fun convert(red: Float, green: Float, blue: Float, destination: FloatArray) {
        val x = rootOf(value = (0.412453f * red + 0.357580f * green + 0.180423f * blue) / 0.950456f)
        val y = rootOf(value = 0.212671f * red + 0.715160f * green + 0.072169f * blue)
        val z = rootOf(value = (0.019334f * red + 0.119193f * green + 0.950227f * blue) / 1.088754f)
        destination[0] = 116f * y - 16f
        destination[1] = 500f * (x - y)
        destination[2] = 200f * (y - z)
    }

    private fun rootOf(value: Float): Float =
        roots[(value * RootSize + 0.5f).toInt().coerceIn(minimumValue = 0, maximumValue = RootSize)]
}
