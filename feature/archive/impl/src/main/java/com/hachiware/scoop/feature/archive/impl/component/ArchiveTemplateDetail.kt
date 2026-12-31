package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import coil3.compose.AsyncImage
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.HorizontalSpacer
import com.hachiware.scoop.core.designsystem.component.ScoopActionButton
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.size.ScoopSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.domain.template.model.ArchivedTemplate
import com.hachiware.scoop.domain.template.model.ArchivedTemplateSticker
import com.hachiware.scoop.core.resource.R as ResourceR

private val TopBarHeight = 56.dp
private const val PreviewAspectRatio = 268f / 376f
private val PreviewHorizontalPadding = 46.dp
private val PreviewTopGap = ScoopSpacing.spacing32
private val PreviewBottomGap = 28.dp
private val StickerSectionHeight = 112.dp
private val StickerCardSize = 80.dp
private val StickerToButtonGap = 67.dp
private val BottomPadding = ScoopSpacing.spacing16

// 낮은 화면에서는 이미지가 PreviewComfortableHeight보다 작아지기 전에 간격부터 MinGap까지 줄인다.
private val MinGap = ScoopSpacing.spacing8
private val PreviewComfortableHeight = 200.dp
private val PreviewMinHeight = 48.dp
private val FixedContentHeight =
    TopBarHeight + StickerSectionHeight + ScoopSize.buttonMd + BottomPadding
private val GapsHeight = PreviewTopGap + PreviewBottomGap + StickerToButtonGap
private val MinContentHeight = FixedContentHeight + MinGap * 3 + PreviewMinHeight

// 이미지가 거의 다 옮겨 왔을 때 스티커와 버튼이 나타난다.
private const val ActionsEnterDelayMillis = 250
private const val ActionsEnterMillis = 200
private const val ActionsExitMillis = 100
private val ButtonSlideDistance = 32.dp

/**
 * 보관함 위에 겹쳐 그리는 템플릿 상세. 목록의 카드 이미지가 상세 이미지로 이어진다.
 *
 * @param template 상세를 연 템플릿. `null`이면 상세를 닫는다.
 * @param stickersOf 템플릿에 적용된 스티커. 아직 불러오지 못했으면 `null`을 반환한다.
 * @param canUseStickers '내 사진으로 꾸미기'를 누를 수 있는지 여부.
 * @param isStickerLoadFailed 스티커를 준비하지 못했다는 안내를 띄울지 여부.
 */
@Composable
internal fun SharedTransitionScope.ArchiveTemplateDetail(
    template: ArchivedTemplate?,
    stickersOf: (ArchivedTemplate) -> List<ArchivedTemplateSticker>?,
    canUseStickers: Boolean,
    isStickerLoadFailed: Boolean,
    onCloseClick: () -> Unit,
    onUseClick: (templateId: Long, stickers: List<ArchivedTemplateSticker>) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = template,
        modifier = modifier.fillMaxSize(),
        // 요소마다 나타나는 때가 달라 화면 전체의 전환은 두지 않는다.
        transitionSpec = { (EnterTransition.None togetherWith ExitTransition.None) using null },
        contentKey = { target -> target?.id },
        label = "ArchiveTemplateDetail",
    ) { target ->
        if (target != null) {
            TemplateDetailContent(
                animatedContentScope = this,
                template = target,
                stickers = stickersOf(target),
                canUseStickers = canUseStickers,
                isStickerLoadFailed = isStickerLoadFailed,
                onCloseClick = onCloseClick,
                onUseClick = { stickers -> onUseClick(target.id, stickers) },
            )
        }
    }
}

@Composable
private fun SharedTransitionScope.TemplateDetailContent(
    animatedContentScope: AnimatedContentScope,
    template: ArchivedTemplate,
    stickers: List<ArchivedTemplateSticker>?,
    canUseStickers: Boolean,
    isStickerLoadFailed: Boolean,
    onCloseClick: () -> Unit,
    onUseClick: (List<ArchivedTemplateSticker>) -> Unit,
) {
    val transition = animatedContentScope.transition
    val isShown = transition.targetState == EnterExitState.Visible
    // 닫힐 때 이 값이 끝날 때까지 상세가 남아 있어 dim이 이미지와 함께 사라진다.
    val detailProgress = transition.animateFloat(
        transitionSpec = { tween(durationMillis = TemplateDetailTransitionMillis) },
        label = "ArchiveTemplateDetailProgress",
    ) { state -> if (state == EnterExitState.Visible) 1f else 0f }
    val actionsProgress = transition.animateFloat(
        transitionSpec = {
            if (targetState == EnterExitState.Visible) {
                tween(durationMillis = ActionsEnterMillis, delayMillis = ActionsEnterDelayMillis)
            } else {
                tween(durationMillis = ActionsExitMillis)
            }
        },
        label = "ArchiveTemplateDetailActionsProgress",
    ) { state -> if (state == EnterExitState.Visible) 1f else 0f }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            // 뒤에 있는 목록으로 터치가 넘어가지 않게 막는다.
            .pointerInput(key1 = Unit) {}
            .drawBehind { drawRect(color = ScoopColors.overlayDim, alpha = detailProgress.value) }
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        val contentHeight = maxHeight.coerceAtLeast(minimumValue = MinContentHeight)
        Column(
            modifier = Modifier
                // 분할 화면처럼 더 줄일 수 없을 만큼 낮으면 스크롤해서 버튼까지 닿게 한다.
                .then(
                    other = if (maxHeight < MinContentHeight) {
                        Modifier.verticalScroll(state = rememberScrollState())
                    } else {
                        Modifier
                    },
                )
                .height(height = contentHeight)
                .padding(bottom = BottomPadding),
        ) {
            TemplateDetailTopBar(
                title = template.name,
                onCloseClick = onCloseClick,
                modifier = Modifier.graphicsLayer { alpha = detailProgress.value },
            )

            VerticalSpacer(height = shrunkGap(gap = PreviewTopGap, contentHeight = contentHeight))

            Box(
                modifier = Modifier
                    .weight(weight = 1f)
                    .fillMaxWidth()
                    .padding(horizontal = PreviewHorizontalPadding),
                contentAlignment = Alignment.Center,
            ) {
                ArchiveTemplateImage(
                    template = template,
                    visible = isShown,
                    detailProgress = { detailProgress.value },
                    modifier = Modifier.aspectRatio(ratio = PreviewAspectRatio),
                )
            }

            VerticalSpacer(
                height = shrunkGap(
                    gap = PreviewBottomGap,
                    contentHeight = contentHeight
                )
            )

            // 스티커를 늦게 불러와도 이미지 크기가 바뀌지 않도록 자리를 잡아 둔다.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = StickerSectionHeight)
                    .graphicsLayer { alpha = actionsProgress.value },
            ) {
                if (stickers != null) AppliedStickers(stickers = stickers)
            }

            VerticalSpacer(
                height = shrunkGap(
                    gap = StickerToButtonGap,
                    contentHeight = contentHeight
                )
            )

            ScoopActionButton(
                text = "내 사진으로 꾸미기",
                onClick = { onUseClick(stickers.orEmpty()) },
                containerColor = ScoopColors.brandDefault,
                contentColor = ScoopColors.textOnBrand,
                modifier = Modifier
                    .padding(horizontal = ScoopLayout.screenPadding)
                    .graphicsLayer {
                        alpha = actionsProgress.value
                        translationY = ButtonSlideDistance.toPx() * (1f - actionsProgress.value)
                    },
                shape = ScoopShapes.chip,
                enabled = isShown && canUseStickers && !stickers.isNullOrEmpty(),
                pressedContainerColor = ScoopColors.brandPressed,
                textStyle = ScoopTypography.headline2,
            )
        }

        ArchiveStickerLoadFailedToast(
            visible = isStickerLoadFailed,
            modifier = Modifier
                .align(alignment = Alignment.BottomCenter)
                .padding(horizontal = ScoopLayout.screenPadding)
                .padding(bottom = BottomPadding + ScoopSize.buttonMd + ScoopSpacing.spacing8),
        )
    }
}

/** 화면이 낮을 때 [gap]을 [MinGap]까지 줄인다. 남는 높이는 이미지가 쓴다. */
private fun shrunkGap(gap: Dp, contentHeight: Dp): Dp {
    val roomForGaps = contentHeight - FixedContentHeight - PreviewComfortableHeight
    return lerp(
        start = MinGap,
        stop = gap,
        fraction = (roomForGaps / GapsHeight).coerceIn(range = 0f..1f)
    )
}

@Composable
private fun TemplateDetailTopBar(
    title: String,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height = TopBarHeight),
    ) {
        Text(
            text = title,
            modifier = Modifier
                .align(alignment = Alignment.Center)
                .padding(horizontal = ScoopSpacing.spacing64),
            color = ScoopColors.textPrimary,
            style = ScoopTypography.headline1,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        // 아이콘의 오른쪽 끝이 화면 여백에 맞도록 터치 영역만 바깥으로 넓힌다.
        Box(
            modifier = Modifier
                .align(alignment = Alignment.CenterEnd)
                .padding(end = ScoopLayout.screenPadding - (ScoopSize.touchMin - ScoopIconSize.size24) / 2)
                .size(size = ScoopSize.touchMin)
                .clickable(
                    interactionSource = null,
                    indication = null,
                    role = Role.Button,
                    onClick = onCloseClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = ResourceR.drawable.ic_close),
                contentDescription = "닫기",
                modifier = Modifier.size(size = ScoopIconSize.size24),
                tint = ScoopColors.textPrimary,
            )
        }
    }
}

@Composable
private fun AppliedStickers(stickers: List<ArchivedTemplateSticker>) {
    Column(verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing12)) {
        Row(
            modifier = Modifier.padding(horizontal = ScoopLayout.screenPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "적용 스티커",
                color = ScoopColors.textSecondary,
                style = ScoopTypography.label1SemiBold,
            )
            HorizontalSpacer(width = ScoopSpacing.spacing8)
            Text(
                text = "${stickers.size}개",
                color = ScoopColors.textTertiary,
                style = ScoopTypography.label2Medium,
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = ScoopLayout.screenPadding),
            horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing10),
        ) {
            items(items = stickers, key = { sticker -> sticker.id }) { sticker ->
                AsyncImage(
                    model = sticker.imageUrl,
                    contentDescription = sticker.name,
                    modifier = Modifier
                        .size(size = StickerCardSize)
                        .background(color = ScoopColors.bgRaised, shape = ScoopShapes.chip)
                        .padding(all = ScoopSpacing.spacing12),
                )
            }
        }
    }
}

@Preview(name = "ArchiveTemplateDetail", showBackground = true, backgroundColor = 0xFF090A0C)
@Preview(
    name = "ArchiveTemplateDetailShort",
    showBackground = true,
    backgroundColor = 0xFF090A0C,
    widthDp = 800,
    heightDp = 360,
)
@Composable
private fun ArchiveTemplateDetailPreview() {
    SharedTransitionLayout {
        ArchiveTemplateDetail(
            template = ArchivedTemplate(
                id = 1L,
                name = "이어폰 그림",
                mood = "MINIMAL",
                imageUrl = "",
            ),
            stickersOf = {
                List(size = 3) { index ->
                    ArchivedTemplateSticker(
                        id = index.toLong(),
                        name = "스티커",
                        firstMood = "AESTHETIC",
                        secondMood = "MINIMAL",
                        imageUrl = ""
                    )
                }
            },
            canUseStickers = true,
            isStickerLoadFailed = false,
            onCloseClick = {},
            onUseClick = { _, _ -> },
        )
    }
}
