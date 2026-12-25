package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveTab
import kotlin.math.roundToInt

private val TabRowHeight = 46.dp
private val TabIndicatorHeight = 2.dp

/** 스티커·템플릿 탭. 선택 표시선은 고른 탭 아래로 미끄러진다. */
@Composable
internal fun ArchiveTabRow(
    selectedTab: ArchiveTab,
    onTabClick: (ArchiveTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = ArchiveTab.entries
    // 표시선이 움직이는 동안 다시 그리지 않도록 값은 배치 단계에서만 읽는다.
    val indicatorPosition = animateFloatAsState(
        targetValue = selectedTab.ordinal.toFloat(),
        label = "ArchiveTabIndicatorPosition",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScoopLayout.screenPadding)
            .height(height = TabRowHeight),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
        ) {
            tabs.forEach { tab ->
                Box(
                    modifier = Modifier
                        .weight(weight = 1f)
                        .height(height = TabRowHeight)
                        .selectable(
                            selected = tab == selectedTab,
                            interactionSource = null,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onTabClick(tab) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tab.label,
                        color = if (tab == selectedTab) ScoopColors.textPrimary else ScoopColors.textTertiary,
                        style = ScoopTypography.body2Medium,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(alignment = Alignment.BottomCenter)
                .fillMaxWidth()
                .height(height = TabIndicatorHeight)
                .background(color = ScoopColors.bgFill),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = 1f / tabs.size)
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints = constraints)
                        layout(width = placeable.width, height = placeable.height) {
                            placeable.placeRelative(
                                x = (placeable.width * indicatorPosition.value).roundToInt(),
                                y = 0,
                            )
                        }
                    }
                    .height(height = TabIndicatorHeight)
                    .background(color = ScoopColors.textPrimary),
            )
        }
    }
}

@Preview(name = "ArchiveTabRow", showBackground = true, backgroundColor = 0xFF090A0C)
@Composable
private fun ArchiveTabRowPreview() {
    ArchiveTabRow(selectedTab = ArchiveTab.Sticker, onTabClick = {})
}
