package com.hachiware.scoop.feature.edit.impl.export

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorNode
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

/**
 * 원점부터 [width]×[height] 크기로 [vector]를 화면의 `painterResource`와 같은 방식으로 그린다.
 *
 * 프레임워크의 `VectorDrawable`은 한 path에 그라데이션 채우기와 단색 테두리가 함께 있으면 테두리에도 그라데이션을
 * 칠해 화면과 달라지므로 쓰지 않는다. trim path는 지원하지 않는다.
 */
internal fun android.graphics.Canvas.drawImageVector(
    vector: ImageVector,
    width: Float,
    height: Float
) {
    CanvasDrawScope().draw(
        // 벡터는 viewport 좌표로만 그리므로 밀도의 영향을 받지 않는다.
        density = Density(density = 1f),
        layoutDirection = LayoutDirection.Ltr,
        canvas = Canvas(c = this),
        size = Size(width = width, height = height),
    ) {
        scale(
            scaleX = width / vector.viewportWidth,
            scaleY = height / vector.viewportHeight,
            pivot = Offset.Zero,
        ) {
            drawNode(node = vector.root)
        }
    }
}

private fun DrawScope.drawNode(node: VectorNode) {
    when (node) {
        is VectorGroup -> withTransform(
            transformBlock = {
                translate(
                    left = node.translationX + node.pivotX,
                    top = node.translationY + node.pivotY
                )
                rotate(degrees = node.rotation, pivot = Offset.Zero)
                scale(scaleX = node.scaleX, scaleY = node.scaleY, pivot = Offset.Zero)
                translate(left = -node.pivotX, top = -node.pivotY)
                if (node.clipPathData.isNotEmpty()) clipPath(path = node.clipPathData.toPath())
            },
        ) {
            node.forEach { child -> drawNode(node = child) }
        }

        is VectorPath -> {
            val path = node.pathData.toPath().apply { fillType = node.pathFillType }
            node.fill?.let { brush -> drawPath(path = path, brush = brush, alpha = node.fillAlpha) }
            node.stroke?.let { brush ->
                drawPath(
                    path = path,
                    brush = brush,
                    alpha = node.strokeAlpha,
                    style = Stroke(
                        width = node.strokeLineWidth,
                        miter = node.strokeLineMiter,
                        cap = node.strokeLineCap,
                        join = node.strokeLineJoin,
                    ),
                )
            }
        }
    }
}
