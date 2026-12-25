package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults

/** 바텀 바 위로 보이는 dim의 높이. */
private val DimHeightAboveBottomBar = 84.dp

// 바텀 바가 오르내리는 시간과 맞춰야 dim의 아래 끝이 바의 위 끝을 따라간다.
private const val DimMoveMillis = 250

// 바텀 바가 있을 때는 dim을 옅게 깔고, 바가 내려가면 온전히 덮는다.
private const val DimAlphaWithBottomBar = 0.7f

/**
 * 목록 아래쪽을 어둡게 덮는 그라데이션. 위 끝은 고정하고, 아래 끝만 바텀 바를 따라 움직인다.
 *
 * @param isBottomBarVisible 바텀 바가 있으면 그 위에서, 없으면 화면 바닥에서 끝난다.
 * @param bottomInset 시스템 내비게이션 바의 높이.
 */
@Composable
internal fun ArchiveBottomDim(
    isBottomBarVisible: Boolean,
    bottomInset: Dp,
    modifier: Modifier = Modifier,
) {
    val bottomBarHeight = ScoopBottomBarDefaults.ReservedBottomSpace + bottomInset
    // 움직이는 동안 다시 구성하지 않도록 두 값은 그리기 단계에서만 읽는다.
    val dimBottomOffset = animateDpAsState(
        targetValue = if (isBottomBarVisible) bottomBarHeight else 0.dp,
        animationSpec = tween(durationMillis = DimMoveMillis),
        label = "ArchiveBottomDimOffset",
    )
    val dimAlpha = animateFloatAsState(
        targetValue = if (isBottomBarVisible) DimAlphaWithBottomBar else 1f,
        animationSpec = tween(durationMillis = DimMoveMillis),
        label = "ArchiveBottomDimAlpha",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height = bottomBarHeight + DimHeightAboveBottomBar)
            .drawBehind {
                val barHeight = dimBottomOffset.value.roundToPx().toFloat()
                val dimHeight = size.height - barHeight
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black),
                        endY = dimHeight,
                    ),
                    size = Size(width = size.width, height = dimHeight),
                    alpha = dimAlpha.value,
                )
                // 바텀 바가 덮는 자리다. 바가 움직이는 동안에도 dim 아래로 목록이 비치지 않게 칠한다.
                drawRect(
                    color = ScoopColors.bgBase,
                    topLeft = Offset(x = 0f, y = dimHeight),
                    size = Size(width = size.width, height = barHeight),
                )
            },
    )
}

@Preview(name = "ArchiveBottomDim", showBackground = true)
@Composable
private fun ArchiveBottomDimPreview() {
    ArchiveBottomDim(isBottomBarVisible = false, bottomInset = 0.dp)
}
