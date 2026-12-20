package com.hachiware.scoop.core.designsystem.component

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
import com.hachiware.scoop.core.resource.R

private const val PressColorTransitionMillis = 150

@Composable
fun ScoopStickerCard(
    @DrawableRes stickerRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScoopStickerCard(onClick = onClick, modifier = modifier) {
        StickerImage(stickerRes = stickerRes, contentDescription = contentDescription)
    }
}

/** 스티커 카드 배경의 가운데에 [content]를 놓는다. */
@Composable
fun ScoopStickerCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var isPressed by remember { mutableStateOf(value = false) }

    ScoopStickerCardContainer(
        isPressed = isPressed,
        modifier = modifier
            .detectPressImmediately { pressed -> isPressed = pressed }
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        content = content,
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
private fun StickerImage(
    @DrawableRes stickerRes: Int,
    contentDescription: String,
) {
    Image(
        painter = painterResource(id = stickerRes),
        contentDescription = contentDescription,
        modifier = Modifier.size(size = 60.dp),
    )
}

@Composable
private fun ScoopStickerCardContainer(
    isPressed: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val containerColor = animateColorAsState(
        targetValue = if (isPressed) ScoopColors.bgFill else ScoopColors.bgSurface,
        animationSpec = tween(durationMillis = PressColorTransitionMillis),
        label = "ScoopStickerCardContainerColor",
    )

    Box(
        modifier = modifier
            .size(size = 100.dp)
            .drawBackground(shape = ScoopShapes.card) { containerColor.value },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Preview(
    name = "ScoopStickerCard · Default / Pressed",
    showBackground = true,
    backgroundColor = 0xFF222427
)
@Composable
private fun ScoopStickerCardPreview() {
    Row(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing16),
    ) {
        ScoopStickerCard(
            stickerRes = R.drawable.ic_sparkle_fill,
            contentDescription = "반짝이 스티커",
            onClick = {},
        )
        ScoopStickerCardContainer(isPressed = true) {
            StickerImage(stickerRes = R.drawable.ic_sparkle_fill, contentDescription = "반짝이 스티커")
        }
    }
}
