package com.hachiware.scoop.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography

private val LabelStartPadding = 14.dp
private val LabelVerticalPadding = 10.dp
private val TextToFoldGap = 14.dp
private val FoldCornerSize = 16.dp
private val TopEndCornerRadius = 8.dp

/** 접힌 모서리 카테고리 라벨의 메인 배경색과 접힌 모서리 색상 쌍. */
@Immutable
data class ScoopCategoryLabelAccentPalette(
    val containerColor: Color,
    val foldColor: Color,
)

private val DefaultCategoryLabelAccentPalettes: List<ScoopCategoryLabelAccentPalette> = listOf(
    ScoopCategoryLabelAccentPalette(
        containerColor = ScoopColors.accentBlue,
        foldColor = ScoopColors.accentBlueFold,
    ),
    ScoopCategoryLabelAccentPalette(
        containerColor = ScoopColors.accentPurple,
        foldColor = ScoopColors.accentPurpleFold,
    ),
    ScoopCategoryLabelAccentPalette(
        containerColor = ScoopColors.accentOrange,
        foldColor = ScoopColors.accentOrangeFold,
    ),
    ScoopCategoryLabelAccentPalette(
        containerColor = ScoopColors.accentPink,
        foldColor = ScoopColors.accentPinkFold,
    ),
)

/** 인덱스에 대응하는 기본 순환 악센트 팔레트(블루 → 퍼플 → 오렌지 → 핑크)를 반환한다. */
fun scoopCategoryLabelAccentPaletteFor(index: Int): ScoopCategoryLabelAccentPalette {
    val safeIndex = index.coerceAtLeast(minimumValue = 0)
    return DefaultCategoryLabelAccentPalettes[safeIndex % DefaultCategoryLabelAccentPalettes.size]
}

/**
 * 좌측 화면 가장자리에 붙어 우측 하단이 접힌 형태의 카테고리 라벨.
 *
 * 우측 상단에만 8dp 라운드를 적용하고, 우측 하단에는 16x16dp 크기의 접힌 모서리 효과를 그린다.
 */
@Composable
fun ScoopFoldedCategoryLabel(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = ScoopColors.accentBlue,
    foldColor: Color = ScoopColors.accentBlueFold,
    textColor: Color = ScoopColors.textOnBrand,
) {
    Box(
        modifier = modifier
            .drawBehind {
                val width = size.width
                val height = size.height
                val topEndRadiusPx = TopEndCornerRadius.toPx().coerceAtMost(maximumValue = height / 2f)
                val foldSizePx = FoldCornerSize.toPx()
                    .coerceAtMost(maximumValue = minOf(a = width, b = height))

                val bodyPath = Path().apply {
                    moveTo(x = 0f, y = 0f)
                    lineTo(x = width - topEndRadiusPx, y = 0f)
                    arcTo(
                        rect = Rect(
                            left = width - topEndRadiusPx * 2f,
                            top = 0f,
                            right = width,
                            bottom = topEndRadiusPx * 2f,
                        ),
                        startAngleDegrees = -90f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false,
                    )
                    lineTo(x = width, y = height - foldSizePx)
                    lineTo(x = width - foldSizePx, y = height)
                    lineTo(x = 0f, y = height)
                    close()
                }
                drawPath(path = bodyPath, color = containerColor)

                val foldPath = Path().apply {
                    moveTo(x = width - foldSizePx, y = height - foldSizePx)
                    lineTo(x = width, y = height - foldSizePx)
                    lineTo(x = width - foldSizePx, y = height)
                    close()
                }
                drawPath(path = foldPath, color = foldColor)
            }
            .padding(
                start = LabelStartPadding,
                top = LabelVerticalPadding,
                end = TextToFoldGap + FoldCornerSize,
                bottom = LabelVerticalPadding,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text,
            color = textColor,
            style = ScoopTypography.label1SemiBold,
        )
    }
}
