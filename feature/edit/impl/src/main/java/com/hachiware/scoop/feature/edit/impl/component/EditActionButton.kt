package com.hachiware.scoop.feature.edit.impl.component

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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import kotlinx.coroutines.flow.collectLatest

// TODO: 공통 컴포넌트로 승격할 때 :core:designsystem으로 옮긴다.

private const val PressColorTransitionMillis = 100

/** 누름 색을 따로 지정하지 않은 버튼의 배경에 덮는 검정의 투명도이다. */
private const val PressedDimAlpha = 0.2f

/** 액션 버튼의 크기이다. 값은 최소 높이이다. */
internal enum class EditActionButtonSize(val minHeight: Dp) {
    /** 56dp */
    Large(minHeight = 56.dp),

    /** 48dp */
    Medium(minHeight = 48.dp),
}

/** 저장 화면의 주요 버튼이다. 노란 배경이며 누르는 동안 배경색이 부드럽게 바뀐다. */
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

/** 저장 화면의 보조 버튼이다. 연회색 배경이다. */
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
        containerColor = ScoopColors.bgInverseSecondary,
        contentColor = ScoopColors.textOnInverse,
    )
}

/**
 * 너비를 채우는 알약형 텍스트 버튼이다. 높이는 [size]의 최소 높이이며 글자가 길어지면 늘어난다.
 * 누르는 동안에는 배경색만 [pressedContainerColor]로 전환되며, 기본값은 [containerColor]를 어둡게 한 색이다.
 */
@Composable
internal fun EditActionButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    size: EditActionButtonSize = EditActionButtonSize.Medium,
    pressedContainerColor: Color =
        Color.Black.copy(alpha = PressedDimAlpha).compositeOver(background = containerColor),
) {
    val interactionSource = remember { MutableInteractionSource() }
    // 누름 상태와 배경색은 composition 밖에서 읽어, 누를 때 리컴포지션이 일어나지 않게 한다.
    val isPressed = interactionSource.collectIsPressedAsState()
    val backgroundColor = remember(containerColor) { Animatable(initialValue = containerColor) }

    LaunchedEffect(backgroundColor, pressedContainerColor) {
        snapshotFlow { isPressed.value }.collectLatest { pressed ->
            backgroundColor.animateTo(
                targetValue = if (pressed) pressedContainerColor else containerColor,
                animationSpec = tween(durationMillis = PressColorTransitionMillis),
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = size.minHeight)
            .clip(shape = ScoopShapes.full)
            .drawBackground(shape = ScoopShapes.full) { backgroundColor.value }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = ScoopSpacing.spacing16),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = contentColor,
            style = ScoopTypography.label1Medium,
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
