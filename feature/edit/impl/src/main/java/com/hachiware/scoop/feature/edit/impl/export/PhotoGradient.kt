package com.hachiware.scoop.feature.edit.impl.export

import android.graphics.Bitmap
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.get
import kotlin.math.roundToInt

internal data class PhotoGradient(
    val top: Int,
    val bottom: Int,
)

private const val BandFraction = 0.2f

/** CIELAB 밝기(L*)의 상한이다. 흰 사진에서도 배경이 밝아지지 않고 위아래가 구분되도록 위를 더 낮게 둔다. */
private const val TopMaxLightness = 35.0
private const val BottomMaxLightness = 55.0

internal fun Bitmap.toPhotoGradient(): PhotoGradient {
    val bandHeight = (height * BandFraction).roundToInt().coerceAtLeast(minimumValue = 1)
    return PhotoGradient(
        top = averageColor(rows = 0 until bandHeight).limitLightness(max = TopMaxLightness),
        bottom = averageColor(rows = height - bandHeight until height)
            .limitLightness(max = BottomMaxLightness),
    )
}

private fun Bitmap.averageColor(rows: IntRange): Int {
    var red = 0
    var green = 0
    var blue = 0
    for (y in rows) {
        for (x in 0 until width) {
            val color = ColorUtils.compositeColors(this[x, y], Color.WHITE)
            red += Color.red(color)
            green += Color.green(color)
            blue += Color.blue(color)
        }
    }
    val count = rows.count() * width
    return Color.rgb(red / count, green / count, blue / count)
}

private fun Int.limitLightness(max: Double): Int {
    val lab = DoubleArray(size = 3)
    ColorUtils.colorToLAB(this, lab)
    return if (lab[0] <= max) this else ColorUtils.LABToColor(max, lab[1], lab[2])
}
