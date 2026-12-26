package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopPrimaryActionButton
import com.hachiware.scoop.core.designsystem.component.ScoopSecondaryActionButton
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography

/** 직접 만든 스티커 [stickerCount]개를 영구 삭제하기 전에 확인하는 바텀시트. */
@Composable
internal fun ArchiveDeleteConfirmSheet(
    stickerCount: Int,
    onConfirmClick: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    ArchiveBottomSheet(onDismissRequest = onDismissRequest) {
        DeleteConfirmContent(
            stickerCount = stickerCount,
            onConfirmClick = onConfirmClick,
            onCancelClick = onDismissRequest,
        )
    }
}

@Composable
private fun DeleteConfirmContent(
    stickerCount: Int,
    onConfirmClick: () -> Unit,
    onCancelClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScoopLayout.sheetPadding)
            .padding(bottom = ScoopSpacing.spacing32),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "스티커 ${stickerCount}개를 삭제할까요?",
            color = ScoopColors.textPrimary,
            style = ScoopTypography.heading2,
            textAlign = TextAlign.Center,
        )
        VerticalSpacer(height = ScoopSpacing.spacing4)
        Text(
            text = "직접 만든 스티커는 삭제하면 복구할 수 없어요",
            color = ScoopColors.textTertiary,
            style = ScoopTypography.body3,
            textAlign = TextAlign.Center,
        )
        VerticalSpacer(height = ScoopSpacing.spacing32)
        Row(horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing12)) {
            ScoopSecondaryActionButton(
                text = "취소",
                onClick = onCancelClick,
                modifier = Modifier.weight(weight = 1f),
            )
            ScoopPrimaryActionButton(
                text = "삭제하기",
                onClick = onConfirmClick,
                modifier = Modifier.weight(weight = 1f),
            )
        }
    }
}

@Preview(name = "ArchiveDeleteConfirmSheet", showBackground = true, backgroundColor = 0xFF090A0C)
@Composable
private fun ArchiveDeleteConfirmSheetPreview() {
    ArchiveBottomSheetPreviewFrame {
        DeleteConfirmContent(
            stickerCount = 2,
            onConfirmClick = {},
            onCancelClick = {},
        )
    }
}
