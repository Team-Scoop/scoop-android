package com.hachiware.scoop.feature.edit.impl.export

import android.graphics.Bitmap
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.get
import kotlin.math.roundToInt

/** 사진 뒤에 까는 세로 그라데이션의 위·아래 끝 색(ARGB)이다. */
internal data class PhotoGradient(
    val top: Int,
    val bottom: Int,
)

/** 색을 뽑는 위·아래 띠의 높이가 사진 높이에서 차지하는 비율이다. */
private const val BandFraction = 0.2f

/** CIELAB 밝기(L*)의 상한이다. 흰 사진에서도 배경이 밝아지지 않고 위아래가 구분되도록 위를 더 낮게 둔다. */
private const val TopMaxLightness = 35.0
private const val BottomMaxLightness = 55.0

/** 위·아래 띠의 평균색에서 색감은 두고 밝기만 제한해 그라데이션을 만든다. 투명한 곳은 흰색으로 본다. */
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
