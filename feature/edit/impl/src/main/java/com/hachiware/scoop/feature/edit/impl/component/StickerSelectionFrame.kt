package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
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

private val HandleSize = ScoopIconSize.size28

private val LineWidth = ScoopStroke.stroke2

/** 스티커를 처음 올렸을 때의 테두리 둥글기다. */
private val FrameRadius = 4.dp

/** 누르면 테두리가 이만큼 넓어진다. 모서리 둥글기는 누르기 전에도 이만큼 더해 눌렸을 때와 같게 둔다. */
private val PressExpansion = ScoopSpacing.spacing4 + LineWidth

internal val StickerFrameInset = HandleSize / 2 + ScoopSpacing.spacing4

/**
 * 선택 여부가 바뀌어도 스티커 위치가 유지되도록 핸들이 차지할 여백은 항상 확보한다.
 * 네 모서리는 핸들 크기의 터치 영역이며, 왼쪽 위만 복제 버튼이 보인다.
 * 누름 진행률 [pressProgress](0~1), 처음 크기 대비 배율 [radiusScale], 테두리·복제 버튼의 불투명도 [decorationAlpha]는
 * 그리기 단계에서만 읽는다.
 */
@Composable
internal fun StickerSelectionFrame(
    selected: Boolean,
    onDuplicateClick: () -> Unit,
    modifier: Modifier = Modifier,
    duplicateHandleModifier: Modifier = Modifier,
    resizeHandleModifier: Modifier = Modifier,
    pressProgress: () -> Float = { 0f },
    radiusScale: () -> Float = { 1f },
    decorationAlpha: () -> Float = { 1f },
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .then(
                    other = if (selected) {
                        Modifier.drawWithContent {
                            drawContent()
                            drawFrameBorder(
                                progress = pressProgress(),
                                frameRadius = FrameRadius * radiusScale(),
                                alpha = decorationAlpha(),
                            )
                        }
                    } else {
                        Modifier
                    },
                )
                .padding(all = StickerFrameInset),
        ) {
            content()
        }

        if (selected) {
            // 누름은 [duplicateHandleModifier]가 처리하고, 접근성 서비스에서는 복제 버튼으로 동작한다.
            DuplicateHandle(
                modifier = Modifier
                    .align(alignment = Alignment.TopStart)
                    .graphicsLayer { alpha = decorationAlpha() }
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        onClick(
                            action = {
                                onDuplicateClick()
                                true
                            },
                        )
                    }
                    .then(other = duplicateHandleModifier),
            )
            listOf(
                elements = arrayOf(Alignment.TopEnd, Alignment.BottomStart, Alignment.BottomEnd),
            ).forEach { corner ->
                Box(
                    modifier = Modifier
                        .align(alignment = corner)
                        .size(size = HandleSize)
                        .semantics { contentDescription = "스티커 크기 조절" }
                        .then(other = resizeHandleModifier),
                )
            }
        }
    }
}

@Composable
private fun DuplicateHandle(modifier: Modifier = Modifier) {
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
    }
}

/** 테두리 선의 중심이 바깥에서 떨어진 거리다. */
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
    name = "StickerSelectionFrame · Selected / Pressed / Default",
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
                true to 0f,
                true to 1f,
                false to 0f
            )
        ).forEach { (selected, progress) ->
            StickerSelectionFrame(
                selected = selected,
                onDuplicateClick = {},
                pressProgress = { progress },
            ) {
                Box(
                    modifier = Modifier.size(size = 80.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_sparkle_fill),
                        contentDescription = "반짝이 스티커",
                        modifier = Modifier
                            .size(size = 60.dp)
                            .rotate(degrees = 18f),
                    )
                }
            }
        }
    }
}
