package com.hachiware.scoop.feature.sticker.impl

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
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
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.feature.sticker.impl.component.StickerCopyToast
import com.hachiware.scoop.feature.sticker.impl.component.StickerDetailScreenBottomPadding
import com.hachiware.scoop.feature.sticker.impl.component.StickerDetailTopBar
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabStickerDetailUiState

private val DetailStickerSize = 205.dp
private val StickerToCopyGap = 30.dp
private val CopyBoxSize = 50.dp
private val CopyBoxEndMargin = 40.dp
private val BottomBookmarkTouchSize = 56.dp
private val BottomActionButtonRadius = 8.dp
private const val SaveSnackbarTransitionMillis = 250

/**
 * 스티커 상세 오버레이 화면.
 * 뒤 화면 위에 반투명 딤과 함께 띄워지며, 닫기 시 이전 화면으로 복귀한다.
 */
@Composable
internal fun StickerTabStickerDetailScreen(
    uiState: StickerTabStickerDetailUiState,
    onCloseClick: () -> Unit,
    onToggleSaveClick: () -> Unit,
    isCopyToastVisible: Boolean = false,
    onCopyClick: () -> Unit = {},
    onOpenInstagramClick: () -> Unit = {},
    onUseInStickerClick: (Int) -> Unit = {},
    saveSnackbarMessage: String? = null,
    saveSnackbarType: ScoopToastType = ScoopToastType.Success,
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
            StickerDetailTopBar(
                title = uiState.stickerName,
                onCloseClick = onCloseClick,
            )

            Spacer(modifier = Modifier.weight(weight = 5f))

            if (!uiState.imageUrl.isNullOrBlank()) {
                val context = LocalContext.current
                val imageRequest = remember(key1 = uiState.imageUrl) {
                    ImageRequest.Builder(context = context)
                        .data(data = uiState.imageUrl)
                        .crossfade(enable = true)
                        .build()
                }
                AsyncImage(
                    model = imageRequest,
                    contentDescription = uiState.stickerName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(size = DetailStickerSize),
                )
            } else if (uiState.imageResId != 0) {
                Image(
                    painter = painterResource(id = uiState.imageResId),
                    contentDescription = uiState.stickerName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(size = DetailStickerSize),
                )
            }

            VerticalSpacer(height = StickerToCopyGap)

            StickerCopyActionRow(onCopyClick = onCopyClick)

            Spacer(modifier = Modifier.weight(weight = 6f))

            StickerDetailTemplateStyleBottomActions(
                isBookmarked = uiState.isSaved,
                isBookmarkEnabled = !uiState.isSaveUpdating,
                onBookmarkClick = onToggleSaveClick,
                onUseClick = { onUseInStickerClick(uiState.imageResId) },
                modifier = Modifier.padding(horizontal = ScoopLayout.screenPadding),
            )

            VerticalSpacer(height = StickerDetailScreenBottomPadding)
        }

        StickerCopyToast(
            visible = isCopyToastVisible,
            onOpenInstagramClick = onOpenInstagramClick,
        )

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
                    type = saveSnackbarType,
                )
            }
        }
    }
}

@Composable
private fun StickerCopyActionRow(
    onCopyClick: () -> Unit,
) {
    val copyInteractionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = CopyBoxEndMargin),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Box(
            modifier = Modifier
                .size(size = CopyBoxSize)
                .clickable(
                    interactionSource = copyInteractionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onCopyClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = ResourceR.drawable.ic_bxs_copy),
                contentDescription = "스티커 복사",
                modifier = Modifier.size(size = ScoopIconSize.size24),
                tint = ScoopColors.textPrimary,
            )
        }
    }
}

@Composable
private fun StickerDetailTemplateStyleBottomActions(
    isBookmarked: Boolean,
    isBookmarkEnabled: Boolean,
    onBookmarkClick: () -> Unit,
    onUseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bookmarkInteractionSource = remember { MutableInteractionSource() }
    val bookmarkIconRes = if (isBookmarked) {
        ResourceR.drawable.ic_bookmark_fill
    } else {
        ResourceR.drawable.ic_bookmark
    }
    val actionShape = remember { RoundedCornerShape(size = BottomActionButtonRadius) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(size = BottomBookmarkTouchSize)
                .clickable(
                    interactionSource = bookmarkInteractionSource,
                    indication = null,
                    enabled = isBookmarkEnabled,
                    role = Role.Button,
                    onClick = onBookmarkClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = bookmarkIconRes),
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
