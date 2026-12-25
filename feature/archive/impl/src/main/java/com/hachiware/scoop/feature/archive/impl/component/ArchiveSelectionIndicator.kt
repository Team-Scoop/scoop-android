package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.resource.R as ResourceR

// 원 아이콘의 안쪽에 딱 들어가, 체크 모양의 빈 곳과 빈 원의 속을 채운다.
private val IndicatorFillSize = 14.dp

/** 선택 모드에서 항목이 선택됐는지 보여주는 원. */
@Composable
internal fun ArchiveSelectionIndicator(
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(size = ScoopIconSize.size20),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size = IndicatorFillSize)
                .background(
                    color = if (selected) ScoopColors.bgBase else ScoopColors.overlayDimLight,
                    shape = CircleShape,
                ),
        )
        Icon(
            painter = painterResource(
                id = if (selected) ResourceR.drawable.ic_circle_check_fill else ResourceR.drawable.ic_circle,
            ),
            contentDescription = if (selected) "선택됨" else "선택 안 됨",
            modifier = Modifier.size(size = ScoopIconSize.size20),
            tint = if (selected) ScoopColors.textPrimary else ScoopColors.textTertiary,
        )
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
