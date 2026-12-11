package com.hachiware.scoop.feature.sticker.impl

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopTopBar
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.domain.template.model.TemplateCategory
import com.hachiware.scoop.domain.template.model.TemplateSticker
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabListUiState

private val TemplateCardSize = 140.dp
private val TemplateCollageImageSize = 52.dp
private val StickerGridBoxSize = 100.dp
private val StickerGridImageSize = 50.dp
private const val StickerGridRepeatCount = 15
private const val BottomBarOverlapMinAlpha = 0.25f

/**
 * 선택한 템플릿의 좌우 페이저와 3열 스티커 목록을 보여주는 상세 화면.
 */
@Composable
internal fun StickerTabListScreen(
    uiState: StickerTabListUiState,
    onBackClick: () -> Unit,
    onTemplateClick: (String) -> Unit = {},
    onStickerClick: (String, Int) -> Unit = { _, _ -> },
) {
    Scaffold(
        topBar = {
            StickerTabListTopBar(onBackClick = onBackClick)
        },
        containerColor = ScoopColors.bgBase,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(color = ScoopColors.bgBase)
                .padding(paddingValues = innerPadding),
        ) {
            VerticalSpacer(ScoopSpacing.spacing16)

            SelectedTemplateChip(
                keyword = uiState.selectedKeyword,
                modifier = Modifier.padding(horizontal = ScoopLayout.screenPadding),
            )

            VerticalSpacer(ScoopSpacing.spacing24)

            TemplateHorizontalPager(
                categories = uiState.categories,
                initialIndex = uiState.selectedCategoryIndex,
                onTemplateClick = onTemplateClick,
            )

            Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing16))

            StickerGridSection(
                stickers = uiState.selectedCategoryStickers,
                onStickerClick = onStickerClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(weight = 1f),
            )
        }
    }
}

@Composable
private fun StickerTabListTopBar(onBackClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }

    ScoopTopBar(
        title = {
            Icon(
                painter = painterResource(id = ResourceR.drawable.ic_chevron_right),
                contentDescription = "뒤로가기",
                modifier = Modifier
                    .size(size = ScoopIconSize.size24)
                    .graphicsLayer { scaleX = -1f }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onBackClick,
                    ),
                tint = ScoopColors.textPrimary,
            )
        },
    )
}

@Composable
private fun SelectedTemplateChip(
    keyword: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(shape = ScoopShapes.full)
            .background(color = ScoopColors.brandDefault)
            .padding(
                horizontal = ScoopSpacing.spacing12,
                vertical = ScoopSpacing.spacing8,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = keyword,
            color = ScoopColors.textOnBrand,
            style = ScoopTypography.headline2,
        )
    }
}

@Composable
private fun TemplateHorizontalPager(
    categories: List<TemplateCategory>,
    initialIndex: Int,
    onTemplateClick: (String) -> Unit,
) {
    if (categories.isEmpty()) return

    val rowState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val snapFling = rememberSnapFlingBehavior(lazyListState = rowState, snapPosition = SnapPosition.Start)

    LazyRow(
        state = rowState,
        flingBehavior = snapFling,
        contentPadding = PaddingValues(horizontal = ScoopLayout.screenPadding),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopLayout.cardGap),
        modifier = Modifier.fillMaxWidth(),
    ) {
        items(
            items = categories,
            key = { category -> category.keyword },
        ) { category ->
            TemplatePagerCard(
                category = category,
                onClick = { onTemplateClick(category.keyword) },
            )
        }
    }
}

@Composable
private fun TemplatePagerCard(
    category: TemplateCategory,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val previewImages = category.stickers.take(n = 3)

    Column(
        modifier = Modifier
            .width(width = TemplateCardSize)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 140dp 정사각형 + 16dp radius(ScoopShapes.card) 내부에 3개 이미지 배치
        Box(
            modifier = Modifier
                .size(size = TemplateCardSize)
                .clip(shape = ScoopShapes.card)
                .background(color = ScoopColors.bgSurface),
        ) {
            previewImages.getOrNull(index = 0)?.let { sticker ->
                Image(
                    painter = painterResource(id = sticker.imageResId),
                    contentDescription = sticker.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(size = TemplateCollageImageSize)
                        .offset(x = 18.dp, y = 20.dp),
                )
            }
            previewImages.getOrNull(index = 1)?.let { sticker ->
                Image(
                    painter = painterResource(id = sticker.imageResId),
                    contentDescription = sticker.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(size = TemplateCollageImageSize)
                        .offset(x = 70.dp, y = 34.dp),
                )
            }
            previewImages.getOrNull(index = 2)?.let { sticker ->
                Image(
                    painter = painterResource(id = sticker.imageResId),
                    contentDescription = sticker.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(size = TemplateCollageImageSize)
                        .offset(x = 40.dp, y = 72.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing8))

        Text(
            text = category.keyword,
            color = ScoopColors.textSecondary,
            style = ScoopTypography.label1Medium,
        )
    }
}

@Composable
private fun StickerGridSection(
    stickers: List<TemplateSticker>,
    onStickerClick: (String, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (stickers.isEmpty()) return

    val repeatedStickers = remember(key1 = stickers) {
        List(size = StickerGridRepeatCount) { index -> stickers[index % stickers.size] }
    }
    val gridState = rememberLazyGridState()
    val bottomBarReservedPx = with(receiver = LocalDensity.current) {
        ScoopBottomBarDefaults.ReservedBottomSpace.toPx()
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(count = 3),
        state = gridState,
        contentPadding = PaddingValues(
            start = ScoopLayout.screenPadding,
            end = ScoopLayout.screenPadding,
            top = ScoopSpacing.spacing8,
            bottom = ScoopBottomBarDefaults.ReservedBottomSpace + ScoopSpacing.spacing16,
        ),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopLayout.cardGap),
        verticalArrangement = Arrangement.spacedBy(space = ScoopLayout.cardGap),
        modifier = modifier,
    ) {
        items(
            count = repeatedStickers.size,
            key = { index -> index },
        ) { index ->
            val sticker = repeatedStickers[index]
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = gridState.bottomBarFadeAlpha(
                            itemIndex = index,
                            bottomBarReservedPx = bottomBarReservedPx,
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                // 100dp 정사각형 배경 내부에 50x50 이미지 배치
                val interactionSource = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(size = StickerGridBoxSize)
                        .clip(shape = ScoopShapes.card)
                        .background(color = ScoopColors.bgSurface)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Button,
                            onClick = {
                                onStickerClick(
                                    sticker.name,
                                    sticker.imageResId,
                                )
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = sticker.imageResId),
                        contentDescription = sticker.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(size = StickerGridImageSize),
                    )
                }
            }
        }
    }
}

/**
 * 아이템이 플로팅 BottomBar 상단보다 아래 영역에 위치할수록 투명도를 낮춰 자연스럽게 흐려지게 한다.
 */
private fun LazyGridState.bottomBarFadeAlpha(
    itemIndex: Int,
    bottomBarReservedPx: Float,
): Float {
    val info = layoutInfo
    val itemInfo = info.visibleItemsInfo.firstOrNull { visible -> visible.index == itemIndex } ?: return 1f
    val fadeStartY = info.viewportEndOffset - bottomBarReservedPx
    val itemBottomY = (itemInfo.offset.y + itemInfo.size.height).toFloat()
    if (itemBottomY <= fadeStartY) return 1f

    val overlapFraction = ((itemBottomY - fadeStartY) / itemInfo.size.height.toFloat())
        .coerceIn(minimumValue = 0f, maximumValue = 1f)
    return lerp(start = 1f, stop = BottomBarOverlapMinAlpha, fraction = overlapFraction)
}
