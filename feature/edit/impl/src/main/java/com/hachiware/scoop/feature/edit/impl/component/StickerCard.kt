package com.hachiware.scoop.feature.edit.impl.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.feature.edit.impl.R

// TODO: 공통 컴포넌트로 승격할 때 :core:designsystem으로 옮긴다.

private const val PressColorTransitionMillis = 150

/** 스티커 하나를 보여주는 100dp 정사각형 카드다. 누르는 동안 배경색이 부드럽게 바뀐다. */
@Composable
internal fun StickerCard(
    @DrawableRes stickerRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isPressed by remember { mutableStateOf(value = false) }

    StickerCardContent(
        stickerRes = stickerRes,
        contentDescription = contentDescription,
        isPressed = isPressed,
        modifier = modifier
            .detectPressImmediately { pressed -> isPressed = pressed }
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    )
}

private fun Modifier.detectPressImmediately(onPressedChange: (Boolean) -> Unit): Modifier =
    pointerInput(key1 = Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            onPressedChange(true)
            waitForUpOrCancellation()
            onPressedChange(false)
        }
    }

@Composable
private fun StickerCardContent(
    @DrawableRes stickerRes: Int,
    contentDescription: String,
    isPressed: Boolean,
    modifier: Modifier = Modifier,
) {
    val containerColor = animateColorAsState(
        targetValue = if (isPressed) ScoopColors.bgFill else ScoopColors.bgSurface,
        animationSpec = tween(durationMillis = PressColorTransitionMillis),
        label = "StickerCardContainerColor",
    )

    Box(
        modifier = modifier
            .size(size = 100.dp)
            .drawBackground(shape = ScoopShapes.card) { containerColor.value },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = stickerRes),
            contentDescription = contentDescription,
            modifier = Modifier.size(size = 60.dp),
        )
    }
}

// TODO(resource-owner): sample_sticker_sparkle은 임시 스티커다. 실제 스티커 에셋이 준비되면 교체한다.
@Preview(
    name = "StickerCard · Default / Pressed",
    showBackground = true,
    backgroundColor = 0xFF232323
)
@Composable
private fun StickerCardPreview() {
    Row(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing16),
    ) {
        StickerCard(
            stickerRes = R.drawable.sample_sticker_sparkle,
            contentDescription = "반짝이 스티커",
            onClick = {},
        )
        StickerCardContent(
            stickerRes = R.drawable.sample_sticker_sparkle,
            contentDescription = "반짝이 스티커",
            isPressed = true,
        )
    }
}
