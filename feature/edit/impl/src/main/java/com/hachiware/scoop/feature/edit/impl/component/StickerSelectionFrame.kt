package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.shape.ScoopStroke
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.resource.R

/** 보이는 복제 버튼의 지름이다. */
internal val HandleSize = ScoopIconSize.size28

/** 보이는 핸들보다 넓게 잡힌다. 겹치는 자리에서는 스티커보다 먼저 눌린다. */
private val HandleTouchSize = 48.dp

private val LineWidth = ScoopStroke.stroke2

/** 스티커를 처음 올렸을 때의 테두리 둥글기다. */
private val FrameRadius = 4.dp

/** 누르면 테두리가 이만큼 넓어진다. 모서리 둥글기는 누르기 전에도 이만큼 더해 눌렸을 때와 같게 둔다. */
private val PressExpansion = ScoopSpacing.spacing4 + LineWidth

internal val StickerFrameInset = HandleSize / 2 + ScoopSpacing.spacing4

/**
 * 스티커에서 사방으로 [StickerFrameInset]만큼 넓힌 자리에 겹쳐 그린다.
 * 네 모서리는 [HandleTouchSize] 크기의 터치 영역이며, 왼쪽 위만 복제 버튼이 보인다.
 * [resizeHandleModifier]는 핸들이 있는 모서리 방향(각 좌표는 -1 또는 1)을 받는다.
 * 누름 진행률 [pressProgress](0~1), 처음 크기 대비 배율 [radiusScale], 테두리·복제 버튼의 불투명도 [decorationAlpha]는
 * 그리기 단계에서만 읽는다.
 */
@Composable
internal fun StickerSelectionFrame(
    onDuplicateClick: () -> Unit,
    modifier: Modifier = Modifier,
    duplicateHandleModifier: Modifier = Modifier,
    resizeHandleModifier: (corner: Offset) -> Modifier = { Modifier },
    pressProgress: () -> Float = { 0f },
    radiusScale: () -> Float = { 1f },
    decorationAlpha: () -> Float = { 1f },
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    drawFrameBorder(
                        progress = pressProgress(),
                        frameRadius = FrameRadius * radiusScale(),
                        alpha = decorationAlpha(),
                    )
                },
        )
        // 누름은 [duplicateHandleModifier]가 처리하고, 접근성 서비스에서는 복제 버튼으로 동작한다.
        DuplicateHandle(
            modifier = Modifier
                .align(alignment = AbsoluteAlignment.TopLeft)
                .graphicsLayer { alpha = decorationAlpha() }
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                    onClick(
                        action = {
                            onDuplicateClick()
                            true
                        },
                    )
                },
            touchModifier = duplicateHandleModifier,
        )
        listOf(
            elements = arrayOf(
                AbsoluteAlignment.TopRight to Offset(x = 1f, y = -1f),
                AbsoluteAlignment.BottomLeft to Offset(x = -1f, y = 1f),
                AbsoluteAlignment.BottomRight to Offset(x = 1f, y = 1f),
            ),
        ).forEach { (alignment, corner) ->
            Box(
                modifier = Modifier
                    .align(alignment = alignment)
                    .size(size = HandleSize)
                    .semantics { contentDescription = "스티커 크기 조절" },
            ) {
                HandleTouchArea(modifier = resizeHandleModifier(corner))
            }
        }
    }
}

@Composable
private fun HandleTouchArea(modifier: Modifier) {
    Box(
        modifier = Modifier
            .requiredSize(size = HandleTouchSize)
            .then(other = modifier),
    )
}

@Composable
private fun DuplicateHandle(
    modifier: Modifier = Modifier,
    touchModifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size = HandleSize)
            .background(color = ScoopColors.bgInverse, shape = ScoopShapes.full),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_copy_fill),
            contentDescription = "스티커 복제",
            modifier = Modifier.size(size = ScoopIconSize.size16),
            tint = ScoopColors.textOnInverse,
        )
        HandleTouchArea(modifier = touchModifier)
    }
}

private fun Density.frameLineInset(progress: Float): Float =
    (HandleSize / 2 - PressExpansion * progress).toPx() + LineWidth.toPx() / 2

private fun Density.frameLineRadius(frameRadius: Dp): Float =
    (frameRadius + PressExpansion).toPx() - LineWidth.toPx() / 2

private fun DrawScope.drawFrameBorder(progress: Float, frameRadius: Dp, alpha: Float) {
    val inset = frameLineInset(progress = progress)
    drawRoundRect(
        color = ScoopColors.borderInverse,
        topLeft = Offset(x = inset, y = inset),
        size = Size(width = size.width - inset * 2, height = size.height - inset * 2),
        cornerRadius = CornerRadius(x = frameLineRadius(frameRadius = frameRadius)),
        style = Stroke(width = LineWidth.toPx()),
        alpha = alpha,
    )
}

@Preview(
    name = "StickerSelectionFrame · Selected / Pressed",
    showBackground = true,
    backgroundColor = 0xFF222427
)
@Composable
private fun StickerSelectionFramePreview() {
    Column(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing40),
    ) {
        listOf(
            elements = arrayOf(
                0f,
                1f,
            )
        ).forEach { progress ->
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(id = R.drawable.ic_sparkle_fill),
                    contentDescription = "반짝이 스티커",
                    modifier = Modifier
                        .padding(all = StickerFrameInset)
                        .size(size = 80.dp),
                )
                StickerSelectionFrame(
                    onDuplicateClick = {},
                    pressProgress = { progress },
                    modifier = Modifier.matchParentSize(),
                )
            }
        }
    }
}
