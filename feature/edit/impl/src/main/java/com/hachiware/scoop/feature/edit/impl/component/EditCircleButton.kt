package com.hachiware.scoop.feature.edit.impl.component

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

// TODO: 공통 컴포넌트로 승격할 때 :core:designsystem으로 옮긴다.

/** 캔버스 사진 위에 놓이는 실행 취소 버튼이다. */
@Composable
internal fun UndoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    EditCircleButton(
        iconRes = R.drawable.ic_flip_backward,
        contentDescription = "실행 취소",
        onClick = onClick,
        modifier = modifier,
        containerColor = ScoopColors.overlayDimLight,
        contentColor = if (enabled) ScoopColors.textOnPhoto else ScoopColors.textDisabled,
        enabled = enabled,
        pressedContainerColor = ScoopColors.overlayDim,
    )
}

/** 캔버스 사진 위에 놓이는 다시 실행 버튼이다. */
@Composable
internal fun RedoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    // TODO(resource-owner): ic_flip_forward(실행 취소 아이콘의 좌우 반전 아이콘)가 없어 ic_flip_backward를 반전해 사용 중이다. 전용 아이콘이 추가되면 교체한다.
    EditCircleButton(
        iconRes = R.drawable.ic_flip_backward,
        contentDescription = "다시 실행",
        onClick = onClick,
        modifier = modifier,
        containerColor = ScoopColors.overlayDimLight,
        contentColor = if (enabled) ScoopColors.textOnPhoto else ScoopColors.textDisabled,
        enabled = enabled,
        pressedContainerColor = ScoopColors.overlayDim,
        mirrorIcon = true,
    )
}

/** 편집 하단 바에서 다음 단계로 이동하는 주요 버튼이다. */
@Composable
internal fun NextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EditCircleButton(
        iconRes = R.drawable.ic_arrow_right,
        contentDescription = "다음",
        onClick = onClick,
        modifier = modifier,
        containerColor = ScoopColors.brandDefault,
        contentColor = ScoopColors.textOnBrand,
        pressedContainerColor = ScoopColors.brandPressed,
    )
}

/** 아이콘 하나를 담는 40dp 원형 버튼이다. [pressedContainerColor]를 지정하면 누르는 동안 배경색이 바뀐다. */
@Composable
internal fun EditCircleButton(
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

@Preview(name = "EditCircleButton", showBackground = true, backgroundColor = 0xFFA5A3A0)
@Composable
private fun EditCircleButtonOnPhotoPreview() {
    Row(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
    ) {
        UndoButton(onClick = {})
        RedoButton(onClick = {})
    }
}

@Preview(name = "NextButton", showBackground = true, backgroundColor = 0xFF111111)
@Composable
private fun NextButtonPreview() {
    NextButton(
        onClick = {},
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
    )
}
