package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography

// TODO: 공통 컴포넌트로 승격할 때 :core:designsystem으로 옮긴다.

private const val SelectionColorTransitionMillis = 150

/**
 * 칩으로 구성한 탭 목록이다. 한 번에 하나만 선택하며, 너비를 넘으면 가로로 스크롤한다.
 * 누름 효과는 표시하지 않으며, 선택이 바뀌면 색상이 부드럽게 전환된다.
 */
@Composable
internal fun EditChipTabRow(
    labels: List<String>,
    selectedIndex: Int,
    onTabClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(all = 0.dp),
) {
    LazyRow(
        modifier = modifier.selectableGroup(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
    ) {
        itemsIndexed(items = labels) { index, label ->
            EditChipTab(
                label = label,
                selected = index == selectedIndex,
                onClick = { onTabClick(index) },
            )
        }
    }
}

@Composable
private fun EditChipTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = animateColorAsState(
        targetValue = if (selected) ScoopColors.brandDefault else ScoopColors.bgFill,
        animationSpec = tween(durationMillis = SelectionColorTransitionMillis),
        label = "EditChipTabContainerColor",
    )
    val contentColor = animateColorAsState(
        targetValue = if (selected) ScoopColors.textOnBrand else ScoopColors.textTertiary,
        animationSpec = tween(durationMillis = SelectionColorTransitionMillis),
        label = "EditChipTabContentColor",
    )

    BasicText(
        text = label,
        modifier = modifier
            .drawBackground(shape = ScoopShapes.full) { containerColor.value }
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(
                horizontal = ScoopSpacing.spacing12,
                vertical = ScoopSpacing.spacing8,
            ),
        style = LocalTextStyle.current.merge(other = ScoopTypography.headline2),
        color = { contentColor.value },
    )
}

@Preview(name = "EditChipTabRow", showBackground = true, backgroundColor = 0xFF232323)
@Composable
private fun EditChipTabRowPreview() {
    var selectedIndex by remember { mutableIntStateOf(value = 0) }

    EditChipTabRow(
        labels = listOf("미니멀", "트렌드", "여행", "감성", "유머"),
        selectedIndex = selectedIndex,
        onTabClick = { selectedIndex = it },
        contentPadding = PaddingValues(all = ScoopSpacing.spacing20),
    )
}
