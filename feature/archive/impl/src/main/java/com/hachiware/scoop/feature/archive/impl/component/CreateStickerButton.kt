package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.size.ScoopSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import kotlin.math.roundToInt
import com.hachiware.scoop.core.resource.R as ResourceR

private const val GradientSolidStop = 0.6f

private const val ExpandMillis = 500
private const val FadeInMillis = 150

/** 글자는 버튼이 어느 정도 펼쳐진 뒤에 나타난다. */
private const val TextFadeInDelayMillis = 40
private const val TextFadeInMillis = 280

/** 빠르게 펼쳐지기 시작해 끝으로 갈수록 길게 감속한다. */
private val ExpandEasing = CubicBezierEasing(a = 0.2f, b = 0f, c = 0f, d = 1f)

private const val CollapseMillis = 250
private const val FadeOutDelayMillis = 60
private const val FadeOutMillis = 220

/** 글자는 버튼이 접히며 잘리기 전에 버튼보다 먼저 흐려진다. */
private const val TextFadeOutMillis = 120

/** 거의 접힌 뒤 사라지기 직전에만 살짝 작아지고, 흐려지는 것과 함께 끝난다. */
private const val ShrinkDelayMillis = 120
private const val ShrinkMillis = 160
private const val ShrunkScale = 0.9f

/**
 * 나만의 스티커 목록 오른쪽 아래에 띄우는 만들기 버튼.
 *
 * 오른쪽 끝은 제자리에 있고 왼쪽 끝이 플러스 아이콘과 함께 움직여, 아이콘 오른쪽으로 글자가 드러나거나 가려진다.
 */
@Composable
internal fun CreateStickerButton(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(durationMillis = FadeInMillis)),
        // 너비가 줄어드는 모습이 보이도록 조금 늦게, 일정한 속도로 흐려진다.
        exit = fadeOut(
            animationSpec = tween(
                durationMillis = FadeOutMillis,
                delayMillis = FadeOutDelayMillis,
                easing = LinearEasing,
            ),
        ),
    ) {
        val expandProgress = transition.animateFloat(
            transitionSpec = {
                if (targetState == EnterExitState.Visible) {
                    tween(durationMillis = ExpandMillis, easing = ExpandEasing)
                } else {
                    tween(durationMillis = CollapseMillis)
                }
            },
            label = "CreateStickerButtonExpandProgress",
        ) { state -> if (state == EnterExitState.Visible) 1f else 0f }

        val textAlpha = transition.animateFloat(
            transitionSpec = {
                if (targetState == EnterExitState.Visible) {
                    tween(
                        durationMillis = TextFadeInMillis,
                        delayMillis = TextFadeInDelayMillis,
                        easing = LinearEasing,
                    )
                } else {
                    tween(durationMillis = TextFadeOutMillis, easing = LinearEasing)
                }
            },
            label = "CreateStickerButtonTextAlpha",
        ) { state -> if (state == EnterExitState.Visible) 1f else 0f }
        val scale = transition.animateFloat(
            transitionSpec = {
                tween(
                    durationMillis = ShrinkMillis,
                    delayMillis = ShrinkDelayMillis
                )
            },
            label = "CreateStickerButtonScale",
        ) { state -> if (state == EnterExitState.PostExit) ShrunkScale else 1f }

        ExpandingButton(
            onClick = onClick,
            expandProgress = { expandProgress.value },
            textAlpha = { textAlpha.value },
            scale = { scale.value },
        )
    }
}

/** [expandProgress], [textAlpha], [scale]은 움직이는 동안 다시 구성하지 않도록 배치하고 그릴 때만 읽는다. */
@Composable
private fun ExpandingButton(
    onClick: () -> Unit,
    expandProgress: () -> Float,
    textAlpha: () -> Float,
    scale: () -> Float,
) {
    Row(
        modifier = Modifier
            .expandToLeft(progress = expandProgress)
            .graphicsLayer {
                scaleX = scale()
                scaleY = scale()
            }
            .clip(shape = ScoopShapes.full)
            // Figma의 primary_gra: 왼쪽 위의 옅은 파랑에서 대각선으로 짙어진다.
            .background(
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0f to ScoopColors.accentBlueFold,
                        GradientSolidStop to ScoopColors.brandDefault,
                    ),
                ),
            )
            .clickable(
                role = Role.Button,
                onClick = onClick,
            )
            // 버튼이 좁아져도 글자를 줄이지 않고 왼쪽부터 놓아 넘치는 부분만 가린다.
            .wrapContentWidth(align = Alignment.Start, unbounded = true)
            .padding(horizontal = ScoopSpacing.spacing12),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(id = ResourceR.drawable.ic_plus),
            contentDescription = null,
            modifier = Modifier.size(size = ScoopIconSize.size16),
            tint = ScoopColors.textOnBrand,
        )
        Text(
            text = "나만의 스티커 만들기",
            modifier = Modifier.graphicsLayer { alpha = textAlpha() },
            color = ScoopColors.textOnBrand,
            style = ScoopTypography.label2SemiBold,
            maxLines = 1,
        )
    }
}

/** 자리는 다 펼친 너비로 잡아 오른쪽 끝을 고정하고, 원형에서 왼쪽으로 [progress]만큼 펼친다. */
private fun Modifier.expandToLeft(progress: () -> Float): Modifier =
    layout { measurable, constraints ->
        val height = ScoopSize.buttonMd.roundToPx()
        val fullWidth = measurable.maxIntrinsicWidth(height = height)
            .coerceAtMost(maximumValue = constraints.maxWidth)
            .coerceAtLeast(minimumValue = height)
        val width = height + ((fullWidth - height) * progress()).roundToInt()
        val placeable =
            measurable.measure(constraints = Constraints.fixed(width = width, height = height))
        layout(width = fullWidth, height = height) {
            placeable.placeRelative(x = fullWidth - width, y = 0)
        }
    }

@Preview(name = "CreateStickerButton")
@Composable
private fun CreateStickerButtonPreview() {
    CreateStickerButton(visible = true, onClick = {})
}
