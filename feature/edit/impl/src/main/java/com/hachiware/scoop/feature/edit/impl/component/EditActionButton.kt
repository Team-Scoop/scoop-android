package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.shape.ScoopStroke
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography

// TODO: 공통 컴포넌트로 승격할 때 :core:designsystem으로 옮긴다.

/** 액션 버튼의 크기이다. 값은 최소 높이이다. */
internal enum class EditActionButtonSize(val minHeight: Dp) {
    /** 56dp */
    Large(minHeight = 56.dp),

    /** 48dp */
    Medium(minHeight = 48.dp),
}

/** 저장 화면의 주요 버튼이다. 노란 배경이며 누르는 동안 배경색이 바뀐다. */
@Composable
internal fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: EditActionButtonSize = EditActionButtonSize.Medium,
) {
    EditActionButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        size = size,
        containerColor = ScoopColors.brandDefault,
        contentColor = ScoopColors.textOnBrand,
        pressedContainerColor = ScoopColors.brandPressed,
    )
}

/** 저장 화면의 보조 버튼이다. 흰 배경에 외곽선을 두른다. */
@Composable
internal fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EditActionButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        containerColor = ScoopColors.bgInverse,
        contentColor = ScoopColors.textOnInverse,
        borderColor = ScoopColors.borderInverse,
    )
}

/** 너비를 채우는 알약형 텍스트 버튼이다. 높이는 [size]의 최소 높이이며 글자가 길어지면 늘어난다. */
@Composable
internal fun EditActionButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    size: EditActionButtonSize = EditActionButtonSize.Medium,
    pressedContainerColor: Color = containerColor,
    borderColor: Color? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val borderModifier = if (borderColor != null) {
        Modifier.border(width = ScoopStroke.stroke1, color = borderColor, shape = ScoopShapes.full)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = size.minHeight)
            .clip(shape = ScoopShapes.full)
            .background(color = if (isPressed) pressedContainerColor else containerColor)
            .then(other = borderModifier)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = ScoopSpacing.spacing16),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = contentColor,
            style = ScoopTypography.headline2,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(name = "EditActionButton", showBackground = true, backgroundColor = 0xFF191919)
@Composable
private fun EditActionButtonPreview() {
    Column(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing12),
    ) {
        PrimaryActionButton(text = "사진 저장", onClick = {}, size = EditActionButtonSize.Large)
        PrimaryActionButton(text = "사진 저장", onClick = {}, size = EditActionButtonSize.Medium)
        SecondaryActionButton(text = "인스타그램 스토리로 공유", onClick = {})
    }
}
