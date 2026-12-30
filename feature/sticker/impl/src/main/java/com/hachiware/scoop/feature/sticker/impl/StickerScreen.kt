package com.hachiware.scoop.feature.sticker.impl

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopBrandTopBar
import com.hachiware.scoop.core.designsystem.component.ScoopFoldedCategoryLabel
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.component.scoopCategoryLabelAccentPaletteFor
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.core.ui.transition.BrandTopBarSharedKey
import com.hachiware.scoop.core.ui.transition.navSharedElement
import com.hachiware.scoop.domain.sticker.model.StickerCategory
import com.hachiware.scoop.feature.sticker.impl.contract.StickerCategorySectionUiModel
import com.hachiware.scoop.feature.sticker.impl.contract.StickerPreviewUiItem
import com.hachiware.scoop.feature.sticker.impl.contract.StickerUiState
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val MaxPreviewStickersPerCategory = 8
private const val RefreshLottieAspectRatio = 1512f / 628f
private const val MaxPullDistanceFraction = 1.2f
private val ContentTopPadding = 16.dp
private val HeaderToStickersGap = 16.dp
private val SectionVerticalGap = 48.dp
private val StickerItemSize = 100.dp
private val StickerItemSpacing = 10.dp
private val ArrowTouchPadding = 8.dp
private val RefreshTriggerThreshold = 84.dp

private val RefreshLottieResIds = listOf(
    ResourceR.raw.lottie_scoop_refresh_daily_4x,
    ResourceR.raw.lottie_scoop_refresh_mood_4x,
    ResourceR.raw.lottie_scoop_refresh_yearend_4x,
)

private fun pickNextRefreshLottie(current: Int? = null): Int {
    val candidates = if (current != null && RefreshLottieResIds.size > 1) {
        RefreshLottieResIds.filter { resId -> resId != current }
    } else {
        RefreshLottieResIds
    }
    return candidates.random()
}

/**
 * 리뉴얼된 스티커 탭 메인 화면.
 * 상단 브랜드 탑바 아래에 depth 1 스티커 카테고리 섹션을 수직 스크롤로 나열하고,
 * 각 섹션 하위에 최대 8개의 100x100dp 스티커 프리뷰를 좌우 스크롤로 표출한다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StickerScreen(
    uiState: StickerUiState,
    onRefresh: () -> Unit = {},
    onCategoryArrowClick: (StickerCategory) -> Unit = {},
    onStickerClick: (StickerPreviewUiItem) -> Unit = {},
    onSearchClick: () -> Unit = {},
) {
    val pullToRefreshState = rememberPullToRefreshState()
    var isRefreshHeaderActive by remember { mutableStateOf(value = false) }
    var refreshSessionId by remember { mutableIntStateOf(value = 0) }
    var refreshLottieResId by remember { mutableIntStateOf(value = pickNextRefreshLottie()) }
    val refreshComposition by rememberLottieComposition(
        spec = LottieCompositionSpec.RawRes(resId = refreshLottieResId),
    )
    val lottieAnimatable = rememberLottieAnimatable()
    val latestComposition by rememberUpdatedState(newValue = refreshComposition)
    val latestIsRefreshing by rememberUpdatedState(newValue = uiState.isRefreshing)

    LaunchedEffect(key1 = refreshSessionId) {
        if (refreshSessionId == 0) return@LaunchedEffect
        val composition = snapshotFlow { latestComposition }.filterNotNull().first()
        lottieAnimatable.animate(
            composition = composition,
            iterations = 1,
            initialProgress = 0f,
        )
        if (latestIsRefreshing) {
            coroutineScope {
                val loopJob = launch {
                    lottieAnimatable.animate(
                        composition = composition,
                        iterations = LottieConstants.IterateForever,
                        initialProgress = 0f,
                    )
                }
                snapshotFlow { latestIsRefreshing }.first { refreshing -> !refreshing }
                loopJob.cancel()
            }
        }
        isRefreshHeaderActive = false
    }

    LaunchedEffect(key1 = isRefreshHeaderActive, key2 = refreshSessionId) {
        if (!isRefreshHeaderActive && refreshSessionId > 0) {
            snapshotFlow { pullToRefreshState.distanceFraction <= 0.01f }
                .first { collapsed -> collapsed }
            refreshLottieResId = pickNextRefreshLottie(current = refreshLottieResId)
            lottieAnimatable.snapTo(composition = null, progress = 0f)
        }
    }

    Scaffold(
        topBar = {
            ScoopBrandTopBar(
                onSearchClick = onSearchClick,
                showSearchAction = false,
                modifier = Modifier.navSharedElement(key = BrandTopBarSharedKey),
            )
        },
        containerColor = ScoopColors.bgBase,
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(color = ScoopColors.bgBase)
                .padding(paddingValues = innerPadding)
                .clipToBounds(),
        ) {
            val density = LocalDensity.current
            val refreshTargetHeight = maxWidth / RefreshLottieAspectRatio
            val pullFraction = pullToRefreshState.distanceFraction.coerceIn(
                minimumValue = 0f,
                maximumValue = MaxPullDistanceFraction,
            )
            val refreshHeaderHeight = refreshTargetHeight * pullFraction
            val refreshHeaderHeightPx = with(receiver = density) { refreshHeaderHeight.toPx() }
            val lottieAlpha = if (isRefreshHeaderActive) {
                1f
            } else {
                pullToRefreshState.distanceFraction.coerceIn(minimumValue = 0f, maximumValue = 1f)
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pullToRefresh(
                        isRefreshing = isRefreshHeaderActive,
                        state = pullToRefreshState,
                        threshold = RefreshTriggerThreshold,
                        onRefresh = {
                            if (!isRefreshHeaderActive) {
                                isRefreshHeaderActive = true
                                refreshSessionId += 1
                                onRefresh()
                            }
                        },
                    ),
            ) {
                if (refreshHeaderHeightPx > 0.5f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(height = refreshHeaderHeight)
                            .clipToBounds(),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        LottieAnimation(
                            composition = refreshComposition,
                            progress = {
                                if (isRefreshHeaderActive) {
                                    lottieAnimatable.progress
                                } else {
                                    0f
                                }
                            },
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(ratio = RefreshLottieAspectRatio)
                                .graphicsLayer { alpha = lottieAlpha },
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { translationY = refreshHeaderHeightPx },
                    verticalArrangement = Arrangement.spacedBy(space = SectionVerticalGap),
                    contentPadding = PaddingValues(
                        top = ContentTopPadding,
                        bottom = ScoopBottomBarDefaults.ReservedBottomSpace + SectionVerticalGap,
                    ),
                ) {
                    itemsIndexed(
                        items = uiState.categorySections,
                        key = { _, section -> section.category.apiValue },
                    ) { sectionIndex, section ->
                        StickerCategorySection(
                            sectionIndex = sectionIndex,
                            section = section,
                            onArrowClick = { onCategoryArrowClick(section.category) },
                            onStickerClick = onStickerClick,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StickerCategorySection(
    sectionIndex: Int,
    section: StickerCategorySectionUiModel,
    onArrowClick: () -> Unit,
    onStickerClick: (StickerPreviewUiItem) -> Unit,
) {
    val palette = scoopCategoryLabelAccentPaletteFor(index = sectionIndex)
    val previewStickers = remember(key1 = section.stickers) {
        section.stickers.take(n = MaxPreviewStickersPerCategory)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        StickerCategoryHeaderRow(
            title = section.category.label,
            containerColor = palette.containerColor,
            foldColor = palette.foldColor,
            onArrowClick = onArrowClick,
        )

        VerticalSpacer(height = HeaderToStickersGap)

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(space = StickerItemSpacing),
            contentPadding = PaddingValues(horizontal = ScoopLayout.screenPadding),
        ) {
            items(
                items = previewStickers,
                key = { sticker -> sticker.id },
            ) { sticker ->
                StickerPreviewTile(
                    sticker = sticker,
                    onClick = { onStickerClick(sticker) },
                )
            }
        }
    }
}

@Composable
private fun StickerCategoryHeaderRow(
    title: String,
    containerColor: androidx.compose.ui.graphics.Color,
    foldColor: androidx.compose.ui.graphics.Color,
    onArrowClick: () -> Unit,
) {
    val arrowInteractionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = ScoopLayout.screenPadding - ArrowTouchPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ScoopFoldedCategoryLabel(
            text = title,
            containerColor = containerColor,
            foldColor = foldColor,
        )

        Box(
            modifier = Modifier
                .clickable(
                    interactionSource = arrowInteractionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onArrowClick,
                )
                .padding(all = ArrowTouchPadding),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = ResourceR.drawable.ic_chevron_right),
                contentDescription = "$title 더보기",
                modifier = Modifier.size(size = ScoopIconSize.size24),
                tint = ScoopColors.textTertiary,
            )
        }
    }
}

@Composable
private fun StickerPreviewTile(
    sticker: StickerPreviewUiItem,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .size(size = StickerItemSize)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (!sticker.imageUrl.isNullOrBlank()) {
            val imageRequest = remember(key1 = sticker.imageUrl) {
                ImageRequest.Builder(context = context)
                    .data(data = sticker.imageUrl)
                    .crossfade(enable = true)
                    .build()
            }
            AsyncImage(
                model = imageRequest,
                contentDescription = sticker.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Image(
                painter = painterResource(id = sticker.imageResId),
                contentDescription = sticker.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
