package com.hachiware.scoop.feature.sticker.impl

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.HorizontalSpacer
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.feature.sticker.impl.component.StickerCopyToast
import com.hachiware.scoop.feature.sticker.impl.component.StickerDetailBottomActions
import com.hachiware.scoop.feature.sticker.impl.component.StickerDetailScreenBottomPadding
import com.hachiware.scoop.feature.sticker.impl.component.StickerDetailTopBar
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabStickerDetailUiState

private val DetailStickerSize = 205.dp
private val StickerToNameGap = 36.dp

/**
 * 스티커 상세 오버레이 화면.
 * 뒤 화면 위에 반투명 딤과 함께 띄워지며, 닫기 시 이전 스티커 탭 리스트로 복귀한다.
 */
@Composable
internal fun StickerTabStickerDetailScreen(
    uiState: StickerTabStickerDetailUiState,
    onCloseClick: () -> Unit,
    onToggleSaveClick: () -> Unit,
    isCopyToastVisible: Boolean = false,
    onCopyClick: () -> Unit = {},
    onOpenInstagramClick: () -> Unit = {},
    onUseInStickerClick: (Int) -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(color = ScoopColors.overlayDim)
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StickerDetailTopBar(onCloseClick = onCloseClick)

            Spacer(modifier = Modifier.weight(weight = 5f))

            Image(
                painter = painterResource(id = uiState.imageResId),
                contentDescription = uiState.stickerName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(size = DetailStickerSize),
            )

            VerticalSpacer(height = StickerToNameGap)

            StickerTitleRow(
                stickerName = uiState.stickerName,
                isSaved = uiState.isSaved,
                onToggleSaveClick = onToggleSaveClick,
            )

            Spacer(modifier = Modifier.weight(weight = 6f))

            StickerDetailBottomActions(
                onCopyClick = onCopyClick,
                onUseClick = { onUseInStickerClick(uiState.imageResId) },
                modifier = Modifier.padding(horizontal = ScoopLayout.screenPadding),
            )

            VerticalSpacer(height = StickerDetailScreenBottomPadding)
        }

        StickerCopyToast(
            visible = isCopyToastVisible,
            onOpenInstagramClick = onOpenInstagramClick,
        )
    }
}

@Composable
private fun StickerTitleRow(
    stickerName: String,
    isSaved: Boolean,
    onToggleSaveClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bookmarkIconRes = if (isSaved) {
        ResourceR.drawable.ic_bookmark_fill
    } else {
        ResourceR.drawable.ic_bookmark
    }
    val bookmarkTint = if (isSaved) ScoopColors.brandDefault else ScoopColors.textPrimary

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stickerName,
            color = ScoopColors.brandLowTemp,
            style = ScoopTypography.heading2,
        )

        HorizontalSpacer(width = ScoopSpacing.spacing8)

        Icon(
            painter = painterResource(id = bookmarkIconRes),
            contentDescription = "저장",
            modifier = Modifier
                .size(size = ScoopIconSize.size24)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onToggleSaveClick,
                ),
            tint = bookmarkTint,
        )
    }
}
