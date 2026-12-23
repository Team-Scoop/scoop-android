package com.hachiware.scoop.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR

private const val SelectionColorTransitionMillis = 150

sealed interface ScoopChipTabItem {
    data class Label(val text: String) : ScoopChipTabItem

    data class Icon(
        @param:DrawableRes val iconRes: Int,
        val contentDescription: String,
    ) : ScoopChipTabItem
}

@Composable
fun ScoopChipTabRow(
    items: List<ScoopChipTabItem>,
    selectedIndex: Int,
    onTabClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(all = 0.dp),
) {
    LazyRow(
        modifier = modifier.selectableGroup(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(items = items) { index, item ->
            ScoopChipTab(
                item = item,
                selected = index == selectedIndex,
                onClick = { onTabClick(index) },
            )
        }
    }
}

@Composable
private fun ScoopChipTab(
    item: ScoopChipTabItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = animateColorAsState(
        targetValue = if (selected) ScoopColors.brandDefault else ScoopColors.bgFill,
        animationSpec = tween(durationMillis = SelectionColorTransitionMillis),
        label = "ScoopChipTabContainerColor",
    )
    val unselectedContentColor = when (item) {
        is ScoopChipTabItem.Label -> ScoopColors.textTertiary
        is ScoopChipTabItem.Icon -> ScoopColors.textPrimary
    }
    val contentColor = animateColorAsState(
        targetValue = if (selected) ScoopColors.textOnBrand else unselectedContentColor,
        animationSpec = tween(durationMillis = SelectionColorTransitionMillis),
        label = "ScoopChipTabContentColor",
    )

    val contentPadding = when (item) {
        is ScoopChipTabItem.Label -> PaddingValues(all = ScoopSpacing.spacing10)
        is ScoopChipTabItem.Icon -> PaddingValues(
            horizontal = ScoopSpacing.spacing10,
            vertical = ScoopSpacing.spacing8,
        )
    }
    val chipModifier = modifier
        .drawBackground(shape = ScoopShapes.chip) { containerColor.value }
        .selectable(
            selected = selected,
            interactionSource = null,
            indication = null,
            role = Role.Tab,
            onClick = onClick,
        )
        .padding(paddingValues = contentPadding)

    when (item) {
        is ScoopChipTabItem.Label -> BasicText(
            text = item.text,
            modifier = chipModifier,
            style = LocalTextStyle.current.merge(other = ScoopTypography.body2Medium),
            color = { contentColor.value },
        )

        is ScoopChipTabItem.Icon -> Icon(
            painter = painterResource(id = item.iconRes),
            contentDescription = item.contentDescription,
            modifier = chipModifier.size(size = ScoopIconSize.size24),
            tint = contentColor.value,
        )
    }
}

@Preview(name = "ScoopChipTabRow", showBackground = true, backgroundColor = 0xFF222427)
@Composable
private fun ScoopChipTabRowPreview() {
    var selectedIndex by remember { mutableIntStateOf(value = 1) }

    ScoopChipTabRow(
        items = listOf(
            elements = arrayOf(
                ScoopChipTabItem.Icon(
                    iconRes = ResourceR.drawable.ic_bookmark,
                    contentDescription = "북마크",
                ),
                ScoopChipTabItem.Label(text = "내 스티커"),
                ScoopChipTabItem.Label(text = "트렌드"),
                ScoopChipTabItem.Label(text = "여행"),
                ScoopChipTabItem.Label(text = "감성"),
                ScoopChipTabItem.Label(text = "유머"),
            ),
        ),
        selectedIndex = selectedIndex,
        onTabClick = { selectedIndex = it },
        contentPadding = PaddingValues(all = ScoopSpacing.spacing20),
    )
}
