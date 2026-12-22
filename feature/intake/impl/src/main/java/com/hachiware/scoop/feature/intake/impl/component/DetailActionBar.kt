package com.hachiware.scoop.feature.intake.impl.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.HorizontalSpacer
import com.hachiware.scoop.core.designsystem.component.ScoopActionButton
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR

private val IconButtonWidth = 56.dp
private val IconButtonHeight = 48.dp
private val ActionButtonWidth = 252.dp

/** 왼쪽 아이콘 버튼과 오른쪽 실행 버튼을 가로로 배치한다. [isActionEnabled]가 아니면 실행 버튼은 회색이며 눌리지 않는다. */
@Composable
internal fun DetailActionBar(
    @DrawableRes iconResId: Int,
    iconContentDescription: String,
    onIconClick: () -> Unit,
    actionText: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActionEnabled: Boolean = true,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = IconButtonWidth, height = IconButtonHeight)
                .clickable(
                    interactionSource = null,
                    indication = null,
                    role = Role.Button,
                    onClick = onIconClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = iconResId),
                contentDescription = iconContentDescription,
                modifier = Modifier.size(size = ScoopIconSize.size24),
                tint = ScoopColors.textPrimary,
            )
        }

        HorizontalSpacer(width = ScoopSpacing.spacing12)

        ScoopActionButton(
            text = actionText,
            onClick = onActionClick,
            containerColor = if (isActionEnabled) ScoopColors.brandDefault else ScoopColors.bgFill,
            contentColor = if (isActionEnabled) ScoopColors.textOnBrand else ScoopColors.textTertiary,
            modifier = Modifier.width(width = ActionButtonWidth),
            shape = ScoopShapes.chip,
            enabled = isActionEnabled,
            pressedContainerColor = ScoopColors.brandPressed,
            textStyle = ScoopTypography.headline2,
        )
    }
}

@Preview(name = "DetailActionBar", widthDp = 360, showBackground = true, backgroundColor = 0xFF090A0C)
@Composable
private fun DetailActionBarPreview() {
    DetailActionBar(
        iconResId = ResourceR.drawable.ic_reset,
        iconContentDescription = "선택 초기화",
        onIconClick = {},
        actionText = "내 스티커로 저장하기",
        onActionClick = {},
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
    )
}
