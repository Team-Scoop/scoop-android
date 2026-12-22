package com.hachiware.scoop.core.designsystem.component

import androidx.compose.animation.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.size.ScoopSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import kotlinx.coroutines.flow.collectLatest

private const val PressColorTransitionMillis = 100

private const val PressedDimAlpha = 0.2f

enum class ScoopActionButtonSize(
    val minHeight: Dp,
    val horizontalPadding: Dp,
    val shape: Shape,
) {
    Large(
        minHeight = ScoopSize.buttonLg,
        horizontalPadding = ScoopSpacing.spacing20,
        shape = ScoopShapes.button,
    ),

    Medium(
        minHeight = ScoopSize.buttonMd,
        horizontalPadding = ScoopSpacing.spacing16,
        shape = ScoopShapes.button,
    ),

    Small(
        minHeight = ScoopSize.buttonSm,
        horizontalPadding = ScoopSpacing.spacing12,
        shape = ScoopShapes.chip,
    ),
}

@Composable
fun ScoopPrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: ScoopActionButtonSize = ScoopActionButtonSize.Medium,
    enabled: Boolean = true,
) {
    ScoopActionButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        size = size,
        enabled = enabled,
        containerColor = if (enabled) ScoopColors.brandDefault else ScoopColors.bgFill,
        contentColor = if (enabled) ScoopColors.textOnBrand else ScoopColors.textDisabled,
        pressedContainerColor = ScoopColors.brandPressed,
        textStyle = when (size) {
            ScoopActionButtonSize.Large -> ScoopTypography.headline2
            ScoopActionButtonSize.Medium -> ScoopTypography.label1SemiBold
            ScoopActionButtonSize.Small -> ScoopTypography.label2SemiBold
        },
    )
}

@Composable
fun ScoopSecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScoopActionButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        containerColor = ScoopColors.bgFill,
        contentColor = ScoopColors.textPrimary,
    )
}

@Composable
fun ScoopActionButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    size: ScoopActionButtonSize = ScoopActionButtonSize.Medium,
    shape: Shape = size.shape,
    enabled: Boolean = true,
    pressedContainerColor: Color =
        Color.Black.copy(alpha = PressedDimAlpha).compositeOver(background = containerColor),
    textStyle: TextStyle = when (size) {
        ScoopActionButtonSize.Large -> ScoopTypography.headline2
        ScoopActionButtonSize.Medium -> ScoopTypography.label1Medium
        ScoopActionButtonSize.Small -> ScoopTypography.label2SemiBold
    },
) {
    val interactionSource = remember { MutableInteractionSource() }
    // 누름 상태와 배경색은 composition 밖에서 읽어, 누를 때 리컴포지션이 일어나지 않게 한다.
    val isPressed = interactionSource.collectIsPressedAsState()
    val backgroundColor = remember(key1 = containerColor) { Animatable(initialValue = containerColor) }

    LaunchedEffect(key1 = backgroundColor, key2 = pressedContainerColor, key3 = enabled) {
        snapshotFlow { isPressed.value }.collectLatest { pressed ->
            backgroundColor.animateTo(
                targetValue = if (enabled && pressed) pressedContainerColor else containerColor,
                animationSpec = tween(durationMillis = PressColorTransitionMillis),
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = size.minHeight)
            .clip(shape = shape)
            .drawBackground(shape = shape) { backgroundColor.value }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = size.horizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = contentColor,
            style = textStyle,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(name = "ScoopActionButton", showBackground = true, backgroundColor = 0xFF191B1D)
@Composable
private fun ScoopActionButtonPreview() {
    Column(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing12),
    ) {
        ScoopPrimaryActionButton(text = "사진 저장", onClick = {}, size = ScoopActionButtonSize.Large)
        ScoopPrimaryActionButton(text = "사진 저장", onClick = {}, size = ScoopActionButtonSize.Medium)
        ScoopSecondaryActionButton(text = "인스타그램 스토리로 공유", onClick = {})
    }
}
