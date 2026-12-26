package com.hachiware.scoop.feature.intake.impl

import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import kotlin.math.min
import kotlin.math.roundToInt

private val TraceWidth = 3.dp
private val TraceGlowWidth = 5.dp
private val TraceGlowBlur = 7.5.dp
private val TracePointSpacing = 2.dp
private const val MinTracePointCount = 64
private const val MaxTracePointCount = 512

// 빛의 머리 앞쪽이 어두워지는 길이(한 바퀴에 대한 비율). 0이면 머리가 점마다 끊겨 움직인다.
private const val TraceHeadLength = 0.01f

// 객체의 짧은 변이 WaveReferenceSide보다 짧으면 그만큼 가늘어진다.
private val WaveWidth = 14.dp
private val WaveBlur = 6.dp
private val WaveReferenceSide = 315.dp
private const val MinWaveScale = 0.4f
private const val WaveOpacity = 0.52f
private const val WavePointCount = 65

// 물결은 한 바퀴 중 이 구간에서만 지나간다. 가운데에서 빛의 머리는 테두리의 아래쪽에 있다.
private const val WaveStart = 0.275f
private const val WaveEnd = 0.975f

// 물결이 객체 바깥에서 들어오고 빠져나가는 구간(전체 이동에 대한 비율).
private const val WaveFadeFraction = 0.2f

/**
 * 잘라 낸 객체의 테두리를 따라 도는 빛과, 안쪽을 지나가는 S자 물결.
 *
 * @param contours 사진 크기에 대한 비율 좌표의 테두리. 이 영역의 비율은 사진과 같아야 한다.
 * @param cycle 빛이 한 바퀴를 도는 동안 0에서 1까지 커지는 값. 그릴 때 읽는다.
 */
@Composable
internal fun CutoutEffect(
    contours: List<List<ImagePoint>>,
    cycle: () -> Float,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val blur = BlurEffect(
                        radiusX = TraceGlowBlur.toPx(),
                        radiusY = TraceGlowBlur.toPx(),
                        edgeTreatment = TileMode.Decal,
                    )
                    // Android 12 미만에서는 번지지 않으므로 숨긴다.
                    if (blur.isSupported()) renderEffect = blur else alpha = 0f
                }
                .drawWithCache {
                    val width = TraceGlowWidth.toPx()
                    val traces = buildTraces(
                        outlines = contours.map { toOutline(contour = it) },
                        profile = listOf(0f to 1f, width to 1f),
                    )
                    onDrawBehind {
                        drawIntoCanvas { canvas ->
                            traces.forEach { it.draw(canvas = canvas.nativeCanvas, head = cycle()) }
                        }
                    }
                },
        )
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val outlines = contours.map { toOutline(contour = it) }
                    val width = TraceWidth.toPx()
                    val traces = buildTraces(
                        outlines = outlines,
                        // 삼각형은 가장자리가 매끄럽게 그려지지 않아 1px에 걸쳐 옅어지게 한다.
                        profile = listOf(
                            -0.5f to 0f,
                            0.5f to 1f,
                            width - 0.5f to 1f,
                            width + 0.5f to 0f,
                        ),
                    )
                    val objectPath = Path().apply {
                        outlines.forEach { outline ->
                            moveTo(x = outline.first().x, y = outline.first().y)
                            outline.drop(n = 1).forEach { lineTo(x = it.x, y = it.y) }
                            close()
                        }
                    }
                    val objectSize = objectPath.getBounds().size
                    val waveScale = (objectSize.minDimension / WaveReferenceSide.toPx())
                        .coerceIn(minimumValue = MinWaveScale, maximumValue = 1f)
                    val wave = Wave(
                        contours = outlines,
                        width = WaveWidth.toPx() * waveScale,
                        blurRadius = WaveBlur.toPx() * waveScale,
                    )
                    onDrawBehind {
                        val head = cycle()
                        clipPath(path = objectPath) {
                            drawIntoCanvas {
                                wave.draw(
                                    canvas = it.nativeCanvas,
                                    progress = (head - WaveStart) / (WaveEnd - WaveStart),
                                )
                            }
                        }
                        drawIntoCanvas { canvas ->
                            traces.forEach { it.draw(canvas = canvas.nativeCanvas, head = head) }
                        }
                    }
                },
        )
    }
}

private fun CacheDrawScope.toOutline(contour: List<ImagePoint>): List<Offset> =
    smoothContour(points = contour.map { Offset(x = it.x * size.width, y = it.y * size.height) })

private fun CacheDrawScope.buildTraces(
    outlines: List<List<Offset>>,
    profile: List<Pair<Float, Float>>,
): List<Trace> = outlines.map { outline ->
    val length = (outline + outline.first())
        .zipWithNext { from, to -> (to - from).getDistance() }
        .sum()
    val pointCount = (length / TracePointSpacing.toPx()).roundToInt()
        .coerceIn(minimumValue = MinTracePointCount, maximumValue = MaxTracePointCount)
    Trace(loop = OutlineLoop(outline = outline, pointCount = pointCount), profile = profile)
}

/** 빛의 머리 [head]에서 뒤로 한 바퀴를 돌며 0까지 옅어진다. */
internal fun traceOpacity(position: Float, head: Float): Float {
    val behind = (head - position).mod(other = 1f)
    val ahead = 1f - behind
    return maxOf(a = 1f - behind, b = 1f - ahead / TraceHeadLength)
}

private class Trace(loop: OutlineLoop, profile: List<Pair<Float, Float>>) {
    private val pointCount = loop.points.size
    private val ribbon = Ribbon(points = loop.points, profile = profile)

    fun draw(canvas: Canvas, head: Float) {
        ribbon.draw(canvas = canvas) {
            traceOpacity(position = it.toFloat() / pointCount, head = head)
        }
    }
}

private class Wave(contours: List<List<Offset>>, width: Float, blurRadius: Float) {
    // 번짐은 흐림 반경의 두 배쯤에서 보이지 않게 된다.
    private val boundary = WaveBoundary(
        contours = contours,
        clearance = width / 2f + blurRadius * 2f,
    )
    private val path = Path()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = ScoopColors.textOnPhoto.toArgb()
        strokeWidth = width
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        maskFilter = BlurMaskFilter(blurRadius, BlurMaskFilter.Blur.NORMAL)
    }

    /** [progress]가 0..1을 벗어나면 그리지 않는다. */
    fun draw(canvas: Canvas, progress: Float) {
        if (progress <= 0f || progress >= 1f) return
        val visibility = smoothStep(value = min(a = progress, b = 1f - progress) / WaveFadeFraction)
        val sweep = smoothStep(value = progress)
        path.rewind()
        repeat(times = WavePointCount) { index ->
            val point = boundary.wavePoint(
                sweep = sweep,
                fraction = index.toFloat() / (WavePointCount - 1),
                hidden = 1f - visibility,
            )
            if (index == 0) {
                path.moveTo(x = point.x, y = point.y)
            } else {
                path.lineTo(x = point.x, y = point.y)
            }
        }
        paint.alpha = (WaveOpacity * visibility * 255).roundToInt()
        canvas.drawPath(path.asAndroidPath(), paint)
    }
}

/**
 * 점마다 불투명도가 다른, 닫힌 흰 띠.
 *
 * 선 하나의 밝기를 길이에 따라 바꾸는 그리기 함수가 없어, 점 사이를 삼각형으로 채운다.
 *
 * @param profile 바깥쪽으로 떨어진 거리(px)와 그 자리의 불투명도
 */
private class Ribbon(points: List<Offset>, private val profile: List<Pair<Float, Float>>) {
    private val pointCount = points.size
    private val positions = buildPositions(points = points)
    private val colors = IntArray(size = pointCount * profile.size)
    private val indices = buildIndices()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ScoopColors.textOnPhoto.toArgb()
    }

    fun draw(canvas: Canvas, opacityAt: (index: Int) -> Float) {
        val rgb = paint.color and 0x00FFFFFF
        var vertex = 0
        repeat(times = pointCount) { index ->
            val opacity = opacityAt(index)
            profile.forEach { (_, sideOpacity) ->
                colors[vertex++] = rgb or ((opacity * sideOpacity * 255).roundToInt() shl 24)
            }
        }
        canvas.drawVertices(
            Canvas.VertexMode.TRIANGLES,
            positions.size,
            positions,
            0,
            null,
            0,
            colors,
            0,
            indices,
            0,
            indices.size,
            paint,
        )
    }

    private fun buildPositions(points: List<Offset>): FloatArray {
        val positions = FloatArray(size = points.size * profile.size * 2)
        val outward = outwardDirections(loop = points)
        var next = 0
        points.forEachIndexed { index, point ->
            profile.forEach { (distance, _) ->
                val position = point + outward[index] * distance
                positions[next++] = position.x
                positions[next++] = position.y
            }
        }
        return positions
    }

    private fun buildIndices(): ShortArray {
        val columns = profile.size
        val indices = ShortArray(size = pointCount * (columns - 1) * 6)
        var next = 0
        repeat(times = pointCount) { index ->
            val from = index * columns
            val to = (index + 1) % pointCount * columns
            repeat(times = columns - 1) { column ->
                for (vertex in intArrayOf(
                    from + column,
                    from + column + 1,
                    to + column,
                    from + column + 1,
                    to + column + 1,
                    to + column,
                )) {
                    indices[next++] = vertex.toShort()
                }
            }
        }
        return indices
    }
}
