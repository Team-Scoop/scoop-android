package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import com.hachiware.scoop.core.resource.R as ResourceR

// 원 아이콘의 안쪽에 딱 들어가, 체크 모양의 빈 곳과 빈 원의 속을 채운다.
private val IndicatorFillSize = 14.dp

/** 선택 모드의 요소가 나타나고 사라지거나 선택 상태가 바뀔 때의 페이드 시간. */
internal const val ArchiveSelectionFadeMillis = 150

private const val SelectedPopScale = 1.2f
private const val SelectedPopPeakMillis = 100
private const val SelectedPopMillis = 260

/** 선택 모드로 들어갈 때 선택 표시가 살짝 커지며 나타난다. */
internal val ArchiveSelectionIndicatorEnter =
    fadeIn(animationSpec = tween(durationMillis = ArchiveSelectionFadeMillis)) +
            scaleIn(
                animationSpec = tween(durationMillis = ArchiveSelectionFadeMillis),
                initialScale = 0.8f,
            )

/** 선택 모드에서 항목이 선택됐는지 보여주는 원. 선택하면 살짝 커졌다가 돌아온다. */
@Composable
internal fun ArchiveSelectionIndicator(
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val currentSelected by rememberUpdatedState(newValue = selected)
    val scale = remember { Animatable(initialValue = 1f) }
    LaunchedEffect(key1 = Unit) {
        // 스크롤해서 다시 보이는 칸은 이미 선택돼 있어도 커지지 않게 첫 값은 건너뛴다.
        snapshotFlow { currentSelected }.drop(count = 1).collectLatest { isSelected ->
            scale.animateTo(
                targetValue = 1f,
                animationSpec = if (isSelected) {
                    keyframes {
                        durationMillis = SelectedPopMillis
                        SelectedPopScale at SelectedPopPeakMillis using ArchiveSlideEasing
                    }
                } else {
                    tween(durationMillis = ArchiveSelectionFadeMillis)
                },
            )
        }
    }

    Crossfade(
        targetState = selected,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .size(size = ScoopIconSize.size20),
        animationSpec = tween(durationMillis = ArchiveSelectionFadeMillis),
        label = "ArchiveSelectionIndicator",
    ) { shownSelected ->
        Box(
            modifier = Modifier.size(size = ScoopIconSize.size20),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(size = IndicatorFillSize)
                    .background(
                        color = if (shownSelected) ScoopColors.bgBase else ScoopColors.overlayDimLight,
                        shape = CircleShape,
                    ),
            )
            Icon(
                painter = painterResource(
                    id = if (shownSelected) ResourceR.drawable.ic_circle_check_fill else ResourceR.drawable.ic_circle,
                ),
                contentDescription = if (shownSelected) "선택됨" else "선택 안 됨",
                modifier = Modifier.size(size = ScoopIconSize.size20),
                tint = if (shownSelected) ScoopColors.textPrimary else ScoopColors.textTertiary,
            )
        }
    }
}

@Preview(name = "ArchiveSelectionIndicator", showBackground = true, backgroundColor = 0xFF222427)
@Composable
private fun ArchiveSelectionIndicatorPreview() {
    Row(horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing12)) {
        ArchiveSelectionIndicator(selected = false)
        ArchiveSelectionIndicator(selected = true)
    }
}
