package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.size.ScoopSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveSortOrder
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveStickerFilter

private const val ChipColorTransitionMillis = 150

/** 스티커 탭의 필터 칩과 정렬 버튼 줄. */
@Composable
internal fun ArchiveStickerListHeader(
    selectedFilter: ArchiveStickerFilter,
    sortOrder: ArchiveSortOrder,
    onFilterClick: (ArchiveStickerFilter) -> Unit,
    onSortClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScoopLayout.screenPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
        ) {
            ArchiveStickerFilter.entries.forEach { filter ->
                FilterChip(
                    text = filter.label,
                    selected = filter == selectedFilter,
                    onClick = { onFilterClick(filter) },
                )
            }
        }
        SortButton(text = stickerSortLabel(filter = selectedFilter, sortOrder = sortOrder), onClick = onSortClick)
    }
}

/** 템플릿 탭의 보관 개수와 정렬 버튼 줄. */
@Composable
internal fun ArchiveTemplateListHeader(
    templateCount: Int,
    sortOrder: ArchiveSortOrder,
    onSortClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScoopLayout.screenPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "보관한 템플릿 $templateCount",
            color = ScoopColors.textTertiary,
            style = ScoopTypography.label2Medium,
        )
        SortButton(text = sortOrder.label, onClick = onSortClick)
    }
}

/** 선택 모드의 전체 선택·해제 버튼, 선택 개수, 정렬 버튼 줄. */
@Composable
internal fun ArchiveSelectionHeader(
    selectedCount: Int,
    isAllSelected: Boolean,
    sortLabel: String,
    onSelectAllClick: () -> Unit,
    onSortClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height = ScoopSize.buttonSm)
            .padding(horizontal = ScoopLayout.screenPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .height(height = ScoopSize.buttonSm)
                .clickable(
                    interactionSource = null,
                    indication = null,
                    onClickLabel = if (isAllSelected) "전체 선택 해제" else "전체 선택",
                    role = Role.Checkbox,
                    onClick = onSelectAllClick,
                ),
            horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing6),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ArchiveSelectionIndicator(selected = isAllSelected)
            Text(
                text = "${selectedCount}개",
                color = ScoopColors.textTertiary,
                style = ScoopTypography.label2Medium,
            )
        }
        SortButton(text = sortLabel, onClick = onSortClick)
    }
}

/** 나만의 스티커는 보관한 것이 아니라 만든 것이므로 최신순의 이름이 다르다. */
internal fun stickerSortLabel(
    filter: ArchiveStickerFilter,
    sortOrder: ArchiveSortOrder,
): String = if (filter == ArchiveStickerFilter.Mine && sortOrder == ArchiveSortOrder.Recent) {
    "최근 만든 순"
} else {
    sortOrder.label
}

@Composable
private fun FilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) ScoopColors.brandDefault else ScoopColors.bgFill,
        animationSpec = tween(durationMillis = ChipColorTransitionMillis),
        label = "ArchiveFilterChipContainerColor",
    )

    Text(
        text = text,
        modifier = Modifier
            .clip(shape = ScoopShapes.chip)
            .background(color = containerColor)
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = ScoopSpacing.spacing10, vertical = ScoopSpacing.spacing8),
        color = if (selected) ScoopColors.textOnBrand else ScoopColors.textTertiary,
        style = if (selected) ScoopTypography.label1SemiBold else ScoopTypography.label1Medium,
    )
}

@Composable
private fun SortButton(
    text: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .height(height = ScoopSize.buttonSm)
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = ScoopColors.textTertiary,
            style = ScoopTypography.label2Medium,
        )
        Icon(
            painter = painterResource(id = ResourceR.drawable.ic_chevron_right),
            contentDescription = null,
            modifier = Modifier
                .size(size = ScoopIconSize.size16)
                .graphicsLayer { rotationZ = 90f },
            tint = ScoopColors.textTertiary,
        )
    }
}

@Preview(name = "ArchiveListHeader", showBackground = true, backgroundColor = 0xFF090A0C)
@Composable
private fun ArchiveListHeaderPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing16)) {
        ArchiveStickerListHeader(
            selectedFilter = ArchiveStickerFilter.Saved,
            sortOrder = ArchiveSortOrder.Recent,
            onFilterClick = {},
            onSortClick = {},
        )
        ArchiveTemplateListHeader(
            templateCount = 6,
            sortOrder = ArchiveSortOrder.Recent,
            onSortClick = {},
        )
    }
}
