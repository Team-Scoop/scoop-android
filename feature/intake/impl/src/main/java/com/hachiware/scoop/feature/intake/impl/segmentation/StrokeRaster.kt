/*
 * 이 파일은 OpenCV의 modules/imgproc/src/drawing.cpp 일부를 Kotlin으로 옮기고 고친 것이다.
 * 아래는 원본 파일의 고지다.
 *
 *                        Intel License Agreement
 *                For Open Source Computer Vision Library
 *
 * Copyright (C) 2000, Intel Corporation, all rights reserved.
 * Third party copyrights are property of their respective owners.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *
 *   * Redistribution's of source code must retain the above copyright notice,
 *     this list of conditions and the following disclaimer.
 *
 *   * Redistribution's in binary form must reproduce the above copyright notice,
 *     this list of conditions and the following disclaimer in the documentation
 *     and/or other materials provided with the distribution.
 *
 *   * The name of Intel Corporation may not be used to endorse or promote products
 *     derived from this software without specific prior written permission.
 *
 * This software is provided by the copyright holders and contributors "as is" and
 * any express or implied warranties, including, but not limited to, the implied
 * warranties of merchantability and fitness for a particular purpose are disclaimed.
 * In no event shall the Intel Corporation or contributors be liable for any direct,
 * indirect, incidental, special, exemplary, or consequential damages
 * (including, but not limited to, procurement of substitute goods or services;
 * loss of use, data, or profits; or business interruption) however caused
 * and on any theory of liability, whether in contract, strict liability,
 * or tort (including negligence or otherwise) arising in any way out of
 * the use of this software, even if advised of the possibility of such damage.
 */
package com.hachiware.scoop.feature.intake.impl.segmentation

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round
import kotlin.math.sqrt

// 좌표의 소수부를 16비트로 나타내는 고정소수점.
private const val FixedShift = 16
private const val FixedOne = 1L shl FixedShift
private const val FixedHalf = FixedOne / 2

private class FixedPoint(val x: Long, val y: Long)

/**
 * 한 변이 [size]픽셀인 정사각형 흑백 그림.
 *
 * 분할 모델은 획의 픽셀 하나에도 결과가 달라진다. 모델이 기대하는 그림과 똑같이 그리도록
 * OpenCV의 `circle`과 `line`의 정수 계산을 그대로 옮겼다. 원본의 고지는 파일 위에 있다.
 */
internal class StrokeRaster(val size: Int) {
    private val pixels = BooleanArray(size = size * size)
    private var isErasing = false

    operator fun get(x: Int, y: Int): Boolean = pixels[y * size + x]

    /** [draw]가 그리는 자리를 칠하는 대신 지운다. */
    fun erase(draw: StrokeRaster.() -> Unit) {
        isErasing = true
        draw()
        isErasing = false
    }

    fun fillRect(left: Int, top: Int, right: Int, bottom: Int) {
        for (y in top..bottom) fillRow(y = y, from = left, to = right)
    }

    fun fillCircle(center: PixelPoint, radius: Int) {
        var error = 0
        var dx = radius
        var dy = 0
        var plus = 1
        var minus = 2 * radius - 1
        while (dx >= dy) {
            fillRow(y = center.y - dy, from = center.x - dx, to = center.x + dx)
            fillRow(y = center.y + dy, from = center.x - dx, to = center.x + dx)
            fillRow(y = center.y - dx, from = center.x - dy, to = center.x + dy)
            fillRow(y = center.y + dx, from = center.x - dy, to = center.x + dy)
            dy++
            error += plus
            plus += 2
            if (error > 0) {
                error -= minus
                dx--
                minus -= 2
            }
        }
    }

    /** 양 끝이 둥근 선을 그린다. [thickness]는 짝수여야 한다. */
    fun drawLine(from: PixelPoint, to: PixelPoint, thickness: Int) {
        val start = FixedPoint(x = from.x * FixedOne, y = from.y * FixedOne)
        val end = FixedPoint(x = to.x * FixedOne, y = to.y * FixedOne)
        val dx = (from.x - to.x).toDouble()
        val dy = (to.y - from.y).toDouble()
        if (from != to) {
            val scale = thickness * FixedHalf / sqrt(x = dx * dx + dy * dy)
            val sideX = round(x = dy * scale).toLong()
            val sideY = round(x = dx * scale).toLong()
            fillQuad(
                corners = listOf(
                    FixedPoint(x = start.x + sideX, y = start.y + sideY),
                    FixedPoint(x = start.x - sideX, y = start.y - sideY),
                    FixedPoint(x = end.x - sideX, y = end.y - sideY),
                    FixedPoint(x = end.x + sideX, y = end.y + sideY),
                ),
            )
        }
        fillCircle(center = from, radius = thickness / 2)
        fillCircle(center = to, radius = thickness / 2)
    }

    private fun fillRow(y: Int, from: Int, to: Int) {
        if (y !in 0 until size) return
        for (x in max(a = from, b = 0)..min(a = to, b = size - 1)) {
            pixels[y * size + x] = !isErasing
        }
    }

    private fun fillPixel(x: Long, y: Long) {
        if (x in 0 until size && y in 0 until size) {
            pixels[(y * size + x).toInt()] = !isErasing
        }
    }

    /** 꼭짓점 네 개로 된 볼록한 도형을 칠한다. */
    private fun fillQuad(corners: List<FixedPoint>) {
        corners.forEachIndexed { index, corner ->
            drawThinLine(from = corners[(index + corners.size - 1) % corners.size], to = corner)
        }

        val topIndex = corners.indices.minBy { corners[it].y }
        val top = corners[topIndex].y.toPixel().toInt()
        val bottom = min(a = corners.maxOf { it.y }.toPixel().toInt(), b = size - 1)
        val edges = listOf(1, corners.size - 1).map { step ->
            QuadEdge(index = topIndex, step = step, endY = top)
        }
        var remaining = corners.size
        for (y in top..bottom) {
            for (edge in edges) {
                if (y < edge.endY) continue
                var from = edge.index
                var to = (from + edge.step) % corners.size
                while (remaining-- > 0) {
                    val endY = corners[to].y.toPixel().toInt()
                    if (endY > y) {
                        val height = (endY - y).toLong()
                        edge.slope =
                            ((corners[to].x - corners[from].x) * 2 + height) / (2 * height)
                        edge.x = corners[from].x
                        edge.endY = endY
                        edge.index = to
                        break
                    }
                    from = to
                    to = (to + edge.step) % corners.size
                }
            }
            if (remaining < 0) return
            fillRow(
                y = y,
                from = edges.minOf { it.x }.toPixel().toInt(),
                to = edges.maxOf { it.x }.toPixel().toInt(),
            )
            edges.forEach { it.x += it.slope }
        }
    }

    private class QuadEdge(var index: Int, val step: Int, var endY: Int) {
        var x = -FixedOne
        var slope = 0L
    }

    private fun drawThinLine(from: FixedPoint, to: FixedPoint) {
        val (start, end) = clip(from = from, to = to) ?: return
        val isWide = abs(n = end.x - start.x) > abs(n = end.y - start.y)
        val isForward = if (isWide) end.x >= start.x else end.y >= start.y
        val first = if (isForward) start else end
        val last = if (isForward) end else start
        val dx = last.x - first.x
        val dy = last.y - first.y

        fillPixel(x = last.x.toPixel(), y = last.y.toPixel())
        if (isWide) {
            val slope = dy * FixedOne / (dx or 1)
            for (step in 0..(dx shr FixedShift)) {
                fillPixel(
                    x = first.x.toPixel() + step,
                    y = (first.y + slope * step).toPixel(),
                )
            }
        } else {
            val slope = dx * FixedOne / (dy or 1)
            for (step in 0..(dy shr FixedShift)) {
                fillPixel(
                    x = (first.x + slope * step).toPixel(),
                    y = first.y.toPixel() + step,
                )
            }
        }
    }

    /** 그림 밖으로 나간 부분을 잘라 낸다. 모두 밖이면 null. */
    private fun clip(from: FixedPoint, to: FixedPoint): Pair<FixedPoint, FixedPoint>? {
        val limit = size * FixedOne - 1
        var x1 = from.x
        var y1 = from.y
        var x2 = to.x
        var y2 = to.y

        fun sideOf(value: Long): Int = if (value < 0) -1 else if (value > limit) 1 else 0
        fun isOutside(): Boolean =
            sideOf(value = x1) * sideOf(value = x2) > 0 || sideOf(value = y1) * sideOf(value = y2) > 0

        if (isOutside()) return null
        if (sideOf(value = y1) != 0) {
            val edge = if (y1 < 0) 0 else limit
            x1 += ((edge - y1).toDouble() * (x2 - x1) / (y2 - y1)).toLong()
            y1 = edge
        }
        if (sideOf(value = y2) != 0) {
            val edge = if (y2 < 0) 0 else limit
            x2 += ((edge - y2).toDouble() * (x2 - x1) / (y2 - y1)).toLong()
            y2 = edge
        }
        if (isOutside()) return null
        if (sideOf(value = x1) != 0) {
            val edge = if (x1 < 0) 0 else limit
            y1 += ((edge - x1).toDouble() * (y2 - y1) / (x2 - x1)).toLong()
            x1 = edge
        }
        if (sideOf(value = x2) != 0) {
            val edge = if (x2 < 0) 0 else limit
            y2 += ((edge - x2).toDouble() * (y2 - y1) / (x2 - x1)).toLong()
            x2 = edge
        }
        return FixedPoint(x = x1, y = y1) to FixedPoint(x = x2, y = y2)
    }
}

private fun Long.toPixel(): Long = (this + FixedHalf) shr FixedShift
