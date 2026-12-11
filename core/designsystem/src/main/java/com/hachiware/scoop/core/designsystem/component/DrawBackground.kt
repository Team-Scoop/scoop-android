package com.hachiware.scoop.core.designsystem.component

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline

internal fun Modifier.drawBackground(
    shape: Shape,
    color: () -> Color,
): Modifier = drawWithCache {
    val outline =
        shape.createOutline(size = size, layoutDirection = layoutDirection, density = this)
    onDrawBehind { drawOutline(outline = outline, color = color()) }
}
