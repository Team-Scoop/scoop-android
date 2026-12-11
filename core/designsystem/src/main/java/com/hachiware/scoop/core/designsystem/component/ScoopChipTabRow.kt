package com.hachiware.scoop.core.designsystem.component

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

private const val SelectionColorTransitionMillis = 150

@Composable
fun ScoopChipTabRow(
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
            ScoopChipTab(
                label = label,
                selected = index == selectedIndex,
                onClick = { onTabClick(index) },
            )
        }
    }
}

@Composable
private fun ScoopChipTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = animateColorAsState(
        targetValue = if (selected) ScoopColors.brandDefault else ScoopColors.bgFill,
        animationSpec = tween(durationMillis = SelectionColorTransitionMillis),
        label = "ScoopChipTabContainerColor",
    )
    val contentColor = animateColorAsState(
        targetValue = if (selected) ScoopColors.textOnBrand else ScoopColors.textTertiary,
        animationSpec = tween(durationMillis = SelectionColorTransitionMillis),
        label = "ScoopChipTabContentColor",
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

@Preview(name = "ScoopChipTabRow", showBackground = true, backgroundColor = 0xFF232323)
@Composable
private fun ScoopChipTabRowPreview() {
    var selectedIndex by remember { mutableIntStateOf(value = 0) }

    ScoopChipTabRow(
        labels = listOf("미니멀", "트렌드", "여행", "감성", "유머"),
        selectedIndex = selectedIndex,
        onTabClick = { selectedIndex = it },
        contentPadding = PaddingValues(all = ScoopSpacing.spacing20),
    )
}
