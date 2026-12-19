package com.hachiware.scoop.feature.home.impl.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopActionButton
import com.hachiware.scoop.core.designsystem.component.ScoopActionButtonSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.feature.home.impl.contract.HomeTemplateSection

private val SelectorItemHorizontalMargin = 108.dp
private val SelectorItemHeight = 38.dp
private val SelectorItemSpacing = 16.dp
private val SelectorItemCornerRadius = 4.dp
private val SelectorItemFoldCornerSize = 14.dp
private val ConfirmButtonBottomMargin = 34.dp
private val ConfirmButtonCornerRadius = 4.dp

/**
 * 홈 화면 '현재 템플릿 표출 영역' 클릭 시 나타나는 템플릿 선택 오버레이.
 *
 * `bgBase` 85% 딤([ScoopColors.overlayDimStrong])으로 뒤 화면 터치·드래그를 차단하고,
 * '오늘의 추천 템플릿'을 포함한 전체 템플릿 중 최대 1개를 선택·해제한 뒤 하단 '확인' 버튼으로 이동한다.
 */
@Composable
internal fun HomeTemplateSelectorOverlay(
    templateSections: List<HomeTemplateSection>,
    selectedSectionIndex: Int?,
    onSectionClick: (Int) -> Unit,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isConfirmEnabled = selectedSectionIndex != null
    val confirmShape = remember { RoundedCornerShape(size = ConfirmButtonCornerRadius) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(color = ScoopColors.overlayDimStrong)
            }
            // 이전 홈 화면으로 탭·세로 드래그 이벤트가 통과하지 않도록 차단한다.
            .pointerInput(key1 = Unit) { detectTapGestures {} }
            .pointerInput(key1 = Unit) { detectVerticalDragGestures { _, _ -> } }
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .align(alignment = Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = SelectorItemHorizontalMargin)
                .padding(bottom = ScoopSpacing.spacing40),
            verticalArrangement = Arrangement.spacedBy(space = SelectorItemSpacing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            templateSections.forEachIndexed { sectionIndex, section ->
                val isSelected = sectionIndex == selectedSectionIndex
                val palette = templateLabelAccentPaletteFor(sectionIndex = sectionIndex)

                TemplateSelectorItem(
                    label = section.title,
                    selected = isSelected,
                    selectedContainerColor = palette.containerColor,
                    selectedFoldColor = palette.foldColor,
                    onClick = { onSectionClick(sectionIndex) },
                )
            }
        }

        ScoopActionButton(
            text = "확인",
            onClick = onConfirmClick,
            containerColor = if (isConfirmEnabled) ScoopColors.brandDefault else ScoopColors.accentInactive,
            contentColor = ScoopColors.textOnBrand,
            modifier = Modifier
                .align(alignment = Alignment.BottomCenter)
                .padding(
                    start = ScoopLayout.screenPadding,
                    end = ScoopLayout.screenPadding,
                    bottom = ConfirmButtonBottomMargin,
                ),
            size = ScoopActionButtonSize.Large,
            shape = confirmShape,
            enabled = isConfirmEnabled,
            pressedContainerColor = ScoopColors.brandPressed,
            textStyle = ScoopTypography.headline2,
        )
    }
}

@Composable
private fun TemplateSelectorItem(
    label: String,
    selected: Boolean,
    selectedContainerColor: Color,
    selectedFoldColor: Color,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val textColor = if (selected) ScoopColors.textOnBrand else Color.White

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height = SelectorItemHeight)
            .drawBehind {
                val width = size.width
                val height = size.height
                val radiusPx = SelectorItemCornerRadius.toPx()
                    .coerceAtMost(maximumValue = minOf(a = width, b = height) / 2f)

                if (!selected) {
                    drawRoundRect(
                        color = ScoopColors.accentInactive,
                        cornerRadius = CornerRadius(x = radiusPx, y = radiusPx),
                    )
                } else {
                    val foldSizePx = SelectorItemFoldCornerSize.toPx()
                        .coerceAtMost(maximumValue = minOf(a = width, b = height))

                    val bodyPath = Path().apply {
                        moveTo(x = radiusPx, y = 0f)
                        lineTo(x = width - radiusPx, y = 0f)
                        arcTo(
                            rect = Rect(
                                left = width - radiusPx * 2f,
                                top = 0f,
                                right = width,
                                bottom = radiusPx * 2f,
                            ),
                            startAngleDegrees = -90f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false,
                        )
                        lineTo(x = width, y = height - foldSizePx)
                        lineTo(x = width - foldSizePx, y = height)
                        lineTo(x = radiusPx, y = height)
                        arcTo(
                            rect = Rect(
                                left = 0f,
                                top = height - radiusPx * 2f,
                                right = radiusPx * 2f,
                                bottom = height,
                            ),
                            startAngleDegrees = 90f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false,
                        )
                        lineTo(x = 0f, y = radiusPx)
                        arcTo(
                            rect = Rect(
                                left = 0f,
                                top = 0f,
                                right = radiusPx * 2f,
                                bottom = radiusPx * 2f,
                            ),
                            startAngleDegrees = 180f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false,
                        )
                        close()
                    }
                    drawPath(path = bodyPath, color = selectedContainerColor)

                    val foldPath = Path().apply {
                        moveTo(x = width - foldSizePx, y = height - foldSizePx)
                        lineTo(x = width, y = height - foldSizePx)
                        lineTo(x = width - foldSizePx, y = height)
                        close()
                    }
                    drawPath(path = foldPath, color = selectedFoldColor)
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = ScoopSpacing.spacing8),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = textColor,
            style = ScoopTypography.label1SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
