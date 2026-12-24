package com.hachiware.scoop.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.resource.R

@Composable
fun ScoopUndoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    ScoopCircleButton(
        iconRes = R.drawable.ic_flip_backward,
        contentDescription = "실행 취소",
        onClick = onClick,
        modifier = modifier,
        containerColor = ScoopColors.overlayDim,
        contentColor = if (enabled) ScoopColors.textOnPhoto else ScoopColors.textDisabledOnPhoto,
        enabled = enabled,
        pressedContainerColor = ScoopColors.overlayDimStrong,
    )
}

@Composable
fun ScoopRedoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    // TODO(resource-owner): ic_flip_forward(실행 취소 아이콘의 좌우 반전 아이콘)가 없어 ic_flip_backward를 반전해 사용 중이다. 전용 아이콘이 추가되면 교체한다.
    ScoopCircleButton(
        iconRes = R.drawable.ic_flip_backward,
        contentDescription = "다시 실행",
        onClick = onClick,
        modifier = modifier,
        containerColor = ScoopColors.overlayDim,
        contentColor = if (enabled) ScoopColors.textOnPhoto else ScoopColors.textDisabledOnPhoto,
        enabled = enabled,
        pressedContainerColor = ScoopColors.overlayDimStrong,
        mirrorIcon = true,
    )
}

@Composable
fun ScoopNextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScoopCircleButton(
        iconRes = R.drawable.ic_arrow_right,
        contentDescription = "다음",
        onClick = onClick,
        modifier = modifier,
        containerColor = ScoopColors.brandDefault,
        contentColor = ScoopColors.textOnBrand,
        pressedContainerColor = ScoopColors.brandPressed,
    )
}

@Composable
fun ScoopCircleButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    pressedContainerColor: Color = containerColor,
    mirrorIcon: Boolean = false,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .size(size = 40.dp)
            .clip(shape = ScoopShapes.full)
            .background(color = if (isPressed) pressedContainerColor else containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            modifier = Modifier
                .size(size = ScoopIconSize.size24)
                .scale(scaleX = if (mirrorIcon) -1f else 1f, scaleY = 1f),
            tint = contentColor,
        )
    }
}

@Preview(name = "ScoopCircleButton", showBackground = true, backgroundColor = 0xFFA5A3A0)
@Composable
private fun ScoopCircleButtonOnPhotoPreview() {
    Row(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
    ) {
        ScoopUndoButton(onClick = {})
        ScoopRedoButton(onClick = {}, enabled = false)
    }
}

@Preview(name = "ScoopNextButton", showBackground = true, backgroundColor = 0xFF090A0C)
@Composable
private fun ScoopNextButtonPreview() {
    ScoopNextButton(
        onClick = {},
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
    )
}
