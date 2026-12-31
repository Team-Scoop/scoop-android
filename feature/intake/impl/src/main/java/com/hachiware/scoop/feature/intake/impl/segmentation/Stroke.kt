package com.hachiware.scoop.feature.intake.impl.segmentation

import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint

// 모델이 학습한 붓의 크기(그림의 픽셀).
private const val StrokeRadius = 2
private const val StrokeThickness = 2

// 나중에 그린 획은 반대쪽 획을 이 크기의 붓으로 지운다.
private const val EraserRadius = 16
private const val EraserThickness = 16

internal enum class Brush { Include, Exclude, Lasso }

/** 모델에 객체나 배경의 위치를 알려 주는 획. [points]는 이미지에 대한 비율이다. */
internal class Stroke(val brush: Brush, val points: List<ImagePoint>)

/** 모델에 넣을 획 그림. */
internal class StrokeImage(val include: StrokeRaster, val exclude: StrokeRaster, val lasso: StrokeRaster)

/**
 * 획을 한 변이 [size]픽셀인 그림으로 그린다.
 *
 * 모델 파일에는 그리는 방법이 없어, MediaPipe Interactive Segmenter 1.5.0이 모델에 넣는 값과
 * 똑같게 맞췄다. 올가미는 선이 아니라 선을 감싸는 직사각형으로 바뀐다.
 */
internal fun drawStrokes(strokes: List<Stroke>, size: Int): StrokeImage {
    val image = StrokeImage(
        include = StrokeRaster(size = size),
        exclude = StrokeRaster(size = size),
        lasso = StrokeRaster(size = size),
    )
    for (stroke in strokes) {
        val points = stroke.points.map { it.toPixel(size = size) }
        when (stroke.brush) {
            Brush.Include -> draw(points = points, on = image.include, eraseFrom = image.exclude)
            Brush.Exclude -> draw(points = points, on = image.exclude, eraseFrom = image.include)
            Brush.Lasso -> image.lasso.fillRect(
                left = points.minOf { it.x },
                top = points.minOf { it.y },
                right = points.maxOf { it.x },
                bottom = points.maxOf { it.y },
            )
        }
    }
    return image
}

private fun draw(points: List<PixelPoint>, on: StrokeRaster, eraseFrom: StrokeRaster) {
    eraseFrom.erase {
        drawPath(points = points, startRadius = EraserRadius, thickness = EraserThickness)
    }
    on.drawPath(points = points, startRadius = StrokeRadius, thickness = StrokeThickness)
}

private fun StrokeRaster.drawPath(points: List<PixelPoint>, startRadius: Int, thickness: Int) {
    fillCircle(center = points.first(), radius = startRadius)
    points.zipWithNext { from, to -> drawLine(from = from, to = to, thickness = thickness) }
}

// Float로 곱하면 정수로 반올림되어 한 픽셀 밀릴 수 있다.
private fun ImagePoint.toPixel(size: Int): PixelPoint = PixelPoint(
    x = (x.toDouble() * size).toInt().coerceIn(minimumValue = 0, maximumValue = size - 1),
    y = (y.toDouble() * size).toInt().coerceIn(minimumValue = 0, maximumValue = size - 1),
)
