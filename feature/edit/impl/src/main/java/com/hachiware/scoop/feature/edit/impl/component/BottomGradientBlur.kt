package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors

private val BottomMaxBlurRadius = 10.dp

/**
 * 아래쪽 [heightFraction] 구간을 위 0dp에서 맨 아래 10dp까지 점점 강하게 흐린다. [progress](0..1)는 나타난 정도이며
 * 그리기 단계에서 읽는다. 흐림은 Android 13(API 33) 이상에서만 적용된다.
 */
internal fun Modifier.bottomGradientBlur(
    heightFraction: Float,
    progress: () -> Float,
): Modifier = blur {
    val radius = BottomMaxBlurRadius * progress()
    if (radius > 0.dp) {
        blurRadiusSpec = BlurRadiusSpec.verticalGradient(
            stops = listOf(
                BlurStop(fraction = 1f - heightFraction, radius = 0.dp),
                BlurStop(fraction = 1f, radius = radius),
            ),
        )
    }
}

/** [bottomGradientBlur] 위에 겹치는, 아래로 갈수록 어두워지는 그라데이션이다. 놓는 위치는 [modifier]로 정한다. */
@Composable
internal fun BottomDimGradient(
    heightFraction: Float,
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(fraction = heightFraction)
            .graphicsLayer { alpha = progress() }
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        ScoopColors.overlayDim
                    )
                ),
            ),
    )
}
