package com.hachiware.scoop.feature.sticker.impl

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.HorizontalSpacer
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.domain.template.model.TemplateSticker
import com.hachiware.scoop.feature.sticker.impl.component.StickerDetailBottomActions
import com.hachiware.scoop.feature.sticker.impl.component.StickerDetailScreenBottomPadding
import com.hachiware.scoop.feature.sticker.impl.component.StickerDetailTopBar
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabTemplateDetailUiState

private val PreviewTopGap = 25.dp
private val PreviewBottomGap = 50.dp
private const val PreviewWidthRatio = 269f
private const val PreviewHeightRatio = 337f
private val AppliedStickersToPagerGap = 18.dp
private val PagerCardSize = 76.dp
private val PagerStickerImageSize = 55.dp
private val PagerToBottomActionsGap = 66.dp

/**
 * 템플릿 상세 오버레이 화면.
 * 뒤 화면 위에 반투명 딤과 함께 띄워지며, 닫기 시 이전 스티커 탭 리스트로 복귀한다.
 */
@Composable
internal fun StickerTabTemplateDetailScreen(
    uiState: StickerTabTemplateDetailUiState,
    onCloseClick: () -> Unit,
    onStickerClick: (String, Int) -> Unit = { _, _ -> },
    onUseInTemplateClick: (List<Int>) -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = ScoopColors.overlayDim)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StickerDetailTopBar(onCloseClick = onCloseClick)

        VerticalSpacer(height = PreviewTopGap)

        TemplatePreviewCard(
            templateName = uiState.templateName,
            modifier = Modifier
                .weight(weight = 1f)
                .fillMaxHeight()
                .aspectRatio(
                    ratio = PreviewWidthRatio / PreviewHeightRatio,
                    matchHeightConstraintsFirst = true,
                ),
        )

        VerticalSpacer(height = PreviewBottomGap)

        AppliedStickersHeader(
            stickerCount = uiState.stickers.size,
            modifier = Modifier.padding(horizontal = ScoopLayout.screenPadding),
        )

        VerticalSpacer(height = AppliedStickersToPagerGap)

        AppliedStickersPager(
            stickers = uiState.stickers,
            onStickerClick = onStickerClick,
        )

        VerticalSpacer(height = PagerToBottomActionsGap)

        StickerDetailBottomActions(
            onUseClick = {
                onUseInTemplateClick(
                    uiState.stickers.map { sticker -> sticker.imageResId },
                )
            },
            modifier = Modifier.padding(horizontal = ScoopLayout.screenPadding),
            showCopyButton = false,
        )

        VerticalSpacer(height = StickerDetailScreenBottomPadding)
    }
}

@Composable
private fun TemplatePreviewCard(
    templateName: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(shape = ScoopShapes.card)
            .background(color = ScoopColors.bgSurface),
    ) {
        // TODO - 데모데이 기준 템플릿 상세 메인 이미지는 공통으로 사용하는 것으로 협의 완료
        Image(
            painter = painterResource(id = ResourceR.drawable.demoday_template_card),
            contentDescription = templateName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

//        Text(
//            text = templateName,
//            color = ScoopColors.textPrimary,
//            style = ScoopTypography.body1Medium,
//            modifier = Modifier
//                .align(alignment = Alignment.BottomStart)
//                .padding(all = ScoopSpacing.spacing20),
//        )
    }
}

@Composable
private fun AppliedStickersHeader(
    stickerCount: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "적용 스티커",
            color = ScoopColors.textSecondary,
            style = ScoopTypography.label1Medium,
        )

        HorizontalSpacer(width = ScoopSpacing.spacing8)

        Text(
            text = "${stickerCount}개",
            color = ScoopColors.textTertiary,
            style = ScoopTypography.label2Medium,
        )
    }
}

@Composable
private fun AppliedStickersPager(
    stickers: List<TemplateSticker>,
    onStickerClick: (String, Int) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = ScoopLayout.screenPadding),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
        modifier = Modifier.fillMaxWidth(),
    ) {
        items(
            items = stickers,
            key = { sticker -> "${sticker.name}_${sticker.imageResId}" },
        ) { sticker ->
            val interactionSource = remember { MutableInteractionSource() }

            Box(
                modifier = Modifier
                    .size(size = PagerCardSize)
                    .clip(shape = ScoopShapes.card)
                    .background(color = ScoopColors.bgSurface)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = { onStickerClick(sticker.name, sticker.imageResId) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = sticker.imageResId),
                    contentDescription = sticker.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(size = PagerStickerImageSize),
                )
            }
        }
    }
}
