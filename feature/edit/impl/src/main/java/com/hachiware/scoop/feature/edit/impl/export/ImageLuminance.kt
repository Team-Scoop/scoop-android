package com.hachiware.scoop.feature.edit.impl.export

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.roundToInt

/** 사진에서 읽은 배경 그라데이션과 자리별 밝기다. */
internal data class PhotoColors(
    val gradient: PhotoGradient,
    val luminance: ImageLuminance,
)

/** 사진이나 스티커의 자리별 상대 휘도(0~1)다. [values]는 왼쪽 위부터 행 순서이고, 투명한 자리는 NaN이다. */
internal class ImageLuminance(
    private val columns: Int,
    private val rows: Int,
    private val values: FloatArray,
) {
    /** [x]·[y]는 이미지의 너비·높이 대비 위치(0~1)다. 투명한 자리는 null이다. */
    fun at(x: Float, y: Float): Float? {
        val column = (x * columns).toInt().coerceIn(minimumValue = 0, maximumValue = columns - 1)
        val row = (y * rows).toInt().coerceIn(minimumValue = 0, maximumValue = rows - 1)
        return values[row * columns + column].takeUnless { value -> value.isNaN() }
    }
}

private const val MaxGridSide = 64
private const val OpaqueAlpha = 0.5f

/** 칸마다 가로세로로 이만큼씩만 읽는다. 모든 픽셀의 휘도를 구하면 스티커가 뜨는 것이 늦어진다. */
private const val SamplesPerCellSide = 2

internal fun Bitmap.toImageLuminance(): ImageLuminance {
    val pixels = IntArray(size = width * height)
    getPixels(pixels, 0, width, 0, 0, width, height)
    return imageLuminance(pixels = pixels, width = width, height = height)
}

/** 긴 변을 [MaxGridSide]칸 이하로 나누고, 칸마다 보이는 픽셀의 평균을 구한다. */
internal fun imageLuminance(pixels: IntArray, width: Int, height: Int): ImageLuminance {
    val fit = (MaxGridSide.toFloat() / maxOf(a = width, b = height)).coerceAtMost(maximumValue = 1f)
    val columns = (width * fit).roundToInt().coerceAtLeast(minimumValue = 1)
    val rows = (height * fit).roundToInt().coerceAtLeast(minimumValue = 1)
    return ImageLuminance(
        columns = columns,
        rows = rows,
        values = FloatArray(size = columns * rows) { index ->
            cellLuminance(
                pixels = pixels,
                width = width,
                height = height,
                left = (index % columns).toFloat() / columns,
                top = (index / columns).toFloat() / rows,
                cellWidth = 1f / columns,
                cellHeight = 1f / rows,
            )
        },
    )
}

/** 절반 넘게 투명한 칸은 NaN이다. */
private fun cellLuminance(
    pixels: IntArray,
    width: Int,
    height: Int,
    left: Float,
    top: Float,
    cellWidth: Float,
    cellHeight: Float,
): Float {
    var sum = 0f
    var visible = 0
    for (sampleY in 0 until SamplesPerCellSide) {
        for (sampleX in 0 until SamplesPerCellSide) {
            val x = (left + cellWidth * (sampleX + 0.5f) / SamplesPerCellSide) * width
            val y = (top + cellHeight * (sampleY + 0.5f) / SamplesPerCellSide) * height
            val column = x.toInt().coerceAtMost(maximumValue = width - 1)
            val row = y.toInt().coerceAtMost(maximumValue = height - 1)
            val color = Color(color = pixels[row * width + column])
            if (color.alpha < OpaqueAlpha) continue
            sum += color.luminance()
            visible++
        }
    }
    return if (visible * 2 < SamplesPerCellSide * SamplesPerCellSide) Float.NaN else sum / visible
}
