package com.hachiware.scoop.feature.home.impl

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.HorizontalSpacer
import com.hachiware.scoop.core.designsystem.component.ScoopActionButton
import com.hachiware.scoop.core.designsystem.component.ScoopActionButtonSize
import com.hachiware.scoop.core.designsystem.component.ScoopToast
import com.hachiware.scoop.core.designsystem.component.ScoopToastType
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.domain.template.model.TemplateSticker
import com.hachiware.scoop.feature.home.impl.contract.HomeTabTemplateDetailUiState

private val DetailTopBarHeight = 56.dp
private val PreviewTopGap = 25.dp
private val PreviewBottomGap = 50.dp
private const val PreviewWidthRatio = 269f
private const val PreviewHeightRatio = 337f
private val PreviewFoldCornerSize = 36.dp
private val AppliedStickersToPagerGap = 18.dp
private val PagerCardSize = 76.dp
private val PagerStickerImageSize = 55.dp
private val PagerToBottomActionsGap = 66.dp
private val BottomHeartTouchSize = 56.dp
private val BottomActionButtonRadius = 8.dp
private val ScreenBottomPadding = 46.dp
private const val SaveSnackbarTransitionMillis = 250
// TODO: 디자인 시스템에 선택된 스티커 카드용 Semantic 컬러 토큰 추가 시 교체 필요
private val SelectedStickerCardColor = Color(color = 0xFF484B4E)

/**
 * 홈 탭에서 템플릿 배너 클릭 시 열리는 템플릿 상세 오버레이 화면.
 * 뒤 화면 위에 반투명 딤과 함께 띄워지며, 닫기 시 홈 화면으로 복귀한다.
 */
@Composable
internal fun HomeTabTemplateDetailScreen(
    uiState: HomeTabTemplateDetailUiState,
    onCloseClick: () -> Unit,
    onStickerClick: (Int) -> Unit = {},
    onHeartClick: () -> Unit = {},
    onUseInTemplateClick: (List<Int>) -> Unit = {},
    saveSnackbarMessage: String? = null,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(color = ScoopColors.overlayDim)
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HomeTemplateDetailTopBar(
                templateName = uiState.templateName,
                onCloseClick = onCloseClick,
            )

            VerticalSpacer(height = PreviewTopGap)

            HomeTemplatePreviewCard(
                previewImageUrl = uiState.previewImageUrl,
                previewImageResId = uiState.previewImageResId,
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

            HomeAppliedStickersHeader(
                stickerCount = uiState.stickers.size,
                modifier = Modifier.padding(horizontal = ScoopLayout.screenPadding),
            )

            VerticalSpacer(height = AppliedStickersToPagerGap)

            HomeAppliedStickersPager(
                stickers = uiState.stickers,
                selectedStickerIndex = uiState.selectedStickerIndex,
                onStickerClick = onStickerClick,
            )

            VerticalSpacer(height = PagerToBottomActionsGap)

            HomeTemplateDetailBottomActions(
                isHeartFilled = uiState.isStickerSelected,
                onHeartClick = onHeartClick,
                onUseClick = {
                    onUseInTemplateClick(
                        uiState.stickers.map { sticker -> sticker.imageResId },
                    )
                },
                modifier = Modifier.padding(horizontal = ScoopLayout.screenPadding),
            )

            VerticalSpacer(height = ScreenBottomPadding)
        }

        AnimatedVisibility(
            visible = saveSnackbarMessage != null,
            enter = slideInVertically(
                animationSpec = tween(durationMillis = SaveSnackbarTransitionMillis),
            ) { height -> height },
            exit = slideOutVertically(
                animationSpec = tween(durationMillis = SaveSnackbarTransitionMillis),
            ) { height -> height },
            modifier = Modifier
                .align(alignment = Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(
                    start = ScoopLayout.screenPadding,
                    end = ScoopLayout.screenPadding,
                    bottom = ScoopSpacing.spacing20,
                ),
        ) {
            if (saveSnackbarMessage != null) {
                ScoopToast(
                    message = saveSnackbarMessage,
                    type = ScoopToastType.Success,
                )
            }
        }
    }
}

@Composable
private fun HomeTemplateDetailTopBar(
    templateName: String,
    onCloseClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height = DetailTopBarHeight)
            .padding(horizontal = ScoopLayout.screenPadding),
    ) {
        // TODO: 실제 서버에서 받은 템플릿 이름 표출 필요
        Text(
            text = templateName,
            color = ScoopColors.textPrimary,
            style = ScoopTypography.headline1,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(alignment = Alignment.Center)
                .padding(horizontal = ScoopSpacing.spacing32),
        )

        Icon(
            painter = painterResource(id = ResourceR.drawable.ic_close),
            contentDescription = "닫기",
            modifier = Modifier
                .align(alignment = Alignment.CenterEnd)
                .size(size = ScoopIconSize.size24)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onCloseClick,
                ),
            tint = ScoopColors.textPrimary,
        )
    }
}

@Composable
private fun HomeTemplatePreviewCard(
    previewImageUrl: String?,
    previewImageResId: Int,
    templateName: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val cornerRadiusPx = with(receiver = density) { ScoopRadius.radius16.toPx() }
    val foldSizePx = with(receiver = density) { PreviewFoldCornerSize.toPx() }

    val foldedCardShape = remember(key1 = cornerRadiusPx, key2 = foldSizePx) {
        GenericShape { size, _ ->
            val width = size.width
            val height = size.height
            val radius = cornerRadiusPx.coerceAtMost(maximumValue = minOf(a = width, b = height) / 2f)
            val fold = foldSizePx.coerceAtMost(maximumValue = minOf(a = width, b = height))

            moveTo(x = radius, y = 0f)
            lineTo(x = width - radius, y = 0f)
            arcTo(
                rect = Rect(
                    left = width - radius * 2f,
                    top = 0f,
                    right = width,
                    bottom = radius * 2f,
                ),
                startAngleDegrees = -90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            lineTo(x = width, y = height - fold)
            lineTo(x = width - fold, y = height)
            lineTo(x = radius, y = height)
            arcTo(
                rect = Rect(
                    left = 0f,
                    top = height - radius * 2f,
                    right = radius * 2f,
                    bottom = height,
                ),
                startAngleDegrees = 90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            lineTo(x = 0f, y = radius)
            arcTo(
                rect = Rect(
                    left = 0f,
                    top = 0f,
                    right = radius * 2f,
                    bottom = radius * 2f,
                ),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            close()
        }
    }

    Box(
        modifier = modifier
            .clip(shape = foldedCardShape)
            .background(color = ScoopColors.bgSurface),
    ) {
        if (!previewImageUrl.isNullOrBlank()) {
            val imageRequest = remember(key1 = previewImageUrl) {
                ImageRequest.Builder(context = context)
                    .data(data = previewImageUrl)
                    .crossfade(enable = true)
                    .build()
            }
            AsyncImage(
                model = imageRequest,
                contentDescription = templateName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (previewImageResId != 0) {
            Image(
                painter = painterResource(id = previewImageResId),
                contentDescription = templateName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // 우측 하단 36dp 접힌 모서리 삼각형
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val width = size.width
                    val height = size.height
                    val fold = PreviewFoldCornerSize.toPx()
                        .coerceAtMost(maximumValue = minOf(a = width, b = height))

                    val foldPath = Path().apply {
                        moveTo(x = width - fold, y = height - fold)
                        lineTo(x = width, y = height - fold)
                        lineTo(x = width - fold, y = height)
                        close()
                    }
                    drawPath(path = foldPath, color = ScoopColors.accentBlueFold)
                },
        )
    }
}

@Composable
private fun HomeAppliedStickersHeader(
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
private fun HomeAppliedStickersPager(
    stickers: List<TemplateSticker>,
    selectedStickerIndex: Int?,
    onStickerClick: (Int) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = ScoopLayout.screenPadding),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
        modifier = Modifier.fillMaxWidth(),
    ) {
        itemsIndexed(
            items = stickers,
            key = { index, sticker -> "${index}_${sticker.name}_${sticker.imageResId}" },
        ) { index, sticker ->
            val isSelected = index == selectedStickerIndex
            val interactionSource = remember { MutableInteractionSource() }
            val backgroundColor = if (isSelected) SelectedStickerCardColor else ScoopColors.bgSurface

            Box(
                modifier = Modifier
                    .size(size = PagerCardSize)
                    .clip(shape = ScoopShapes.card)
                    .background(color = backgroundColor)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = { onStickerClick(index) },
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

@Composable
private fun HomeTemplateDetailBottomActions(
    isHeartFilled: Boolean,
    onHeartClick: () -> Unit,
    onUseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val heartInteractionSource = remember { MutableInteractionSource() }
    val heartIconRes = if (isHeartFilled) {
        ResourceR.drawable.ic_heart_fill
    } else {
        ResourceR.drawable.ic_heart
    }
    val actionShape = remember { RoundedCornerShape(size = BottomActionButtonRadius) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(size = BottomHeartTouchSize)
                .clickable(
                    interactionSource = heartInteractionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onHeartClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = heartIconRes),
                contentDescription = "저장",
                modifier = Modifier.size(size = ScoopIconSize.size24),
                tint = ScoopColors.textPrimary,
            )
        }

        HorizontalSpacer(width = ScoopSpacing.spacing12)

        ScoopActionButton(
            text = "내 사진으로 꾸미기",
            onClick = onUseClick,
            containerColor = ScoopColors.brandDefault,
            contentColor = ScoopColors.textOnBrand,
            modifier = Modifier.weight(weight = 1f),
            size = ScoopActionButtonSize.Large,
            shape = actionShape,
            pressedContainerColor = ScoopColors.brandPressed,
            textStyle = ScoopTypography.headline2,
        )
    }
}
