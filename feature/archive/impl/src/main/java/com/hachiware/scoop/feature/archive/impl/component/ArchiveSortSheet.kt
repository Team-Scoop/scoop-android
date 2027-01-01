package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.domain.archive.model.ArchiveSortOrder
import com.hachiware.scoop.feature.archive.impl.contract.label
import com.hachiware.scoop.core.resource.R as ResourceR

private val SheetBottomPadding = 36.dp

/**
 * 목록의 정렬 기준을 고르는 바텀시트.
 *
 * @param labelOf 기준의 이름. 보고 있는 목록에 따라 다르게 부를 수 있다.
 */
@Composable
internal fun ArchiveSortSheet(
    selectedOrder: ArchiveSortOrder,
    labelOf: (ArchiveSortOrder) -> String,
    onOrderClick: (ArchiveSortOrder) -> Unit,
    onDismissRequest: () -> Unit,
) {
    ArchiveBottomSheet(onDismissRequest = onDismissRequest) {
        SortContent(
            selectedOrder = selectedOrder,
            labelOf = labelOf,
            onOrderClick = onOrderClick,
        )
    }
}

@Composable
private fun SortContent(
    selectedOrder: ArchiveSortOrder,
    labelOf: (ArchiveSortOrder) -> String,
    onOrderClick: (ArchiveSortOrder) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            // 가로 화면이나 큰 글꼴에서 높이를 넘쳐도 모든 기준을 고를 수 있게 한다.
            .verticalScroll(state = rememberScrollState())
            .padding(top = ScoopSpacing.spacing4, bottom = SheetBottomPadding),
    ) {
        Text(
            text = "정렬",
            modifier = Modifier
                .padding(horizontal = ScoopLayout.sheetPadding)
                .semantics { heading() },
            color = ScoopColors.textPrimary,
            style = ScoopTypography.headline1,
        )
        VerticalSpacer(height = ScoopSpacing.spacing16)
        Column(modifier = Modifier.selectableGroup()) {
            ArchiveSortOrder.entries.forEach { sortOrder ->
                SortOrderRow(
                    text = labelOf(sortOrder),
                    selected = sortOrder == selectedOrder,
                    onClick = { onOrderClick(sortOrder) },
                )
            }
        }
    }
}

@Composable
private fun SortOrderRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = ScoopLayout.sheetPadding, vertical = ScoopSpacing.spacing12),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(weight = 1f),
            color = if (selected) ScoopColors.brandDefault else ScoopColors.textPrimary,
            style = ScoopTypography.body2Medium,
        )
        if (selected) {
            Icon(
                painter = painterResource(id = ResourceR.drawable.ic_check),
                contentDescription = null,
                modifier = Modifier.size(size = ScoopIconSize.size20),
                tint = ScoopColors.brandDefault,
            )
        }
    }
}

@Preview(name = "ArchiveSortSheet", showBackground = true, backgroundColor = 0xFF090A0C)
@Composable
private fun ArchiveSortSheetPreview() {
    ArchiveBottomSheetPreviewFrame {
        SortContent(
            selectedOrder = ArchiveSortOrder.Recent,
            labelOf = { sortOrder -> sortOrder.label },
            onOrderClick = {},
        )
    }
}
