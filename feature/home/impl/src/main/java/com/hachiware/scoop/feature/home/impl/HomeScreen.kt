package com.hachiware.scoop.feature.home.impl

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as colorLerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp as floatLerp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.HorizontalSpacer
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopBrandTopBar
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.domain.template.model.MoodDiscoveryCategory
import com.hachiware.scoop.domain.template.model.TodayScoopCategory
import com.hachiware.scoop.feature.home.impl.contract.HomeUiState
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.floor

private val BannerWidth = 296.dp
private val BannerActiveHeight = 360.dp
private val BannerInactiveHeight = 324.dp
private val BannerPageSpacing = 16.dp
private val BannerToIndicatorGap = 20.dp
private val IndicatorTrackWidth = 96.dp
private val IndicatorHeight = 3.dp
private val BannerGradientSize = 300.dp
private val HomeSectionSpacing = 32.dp
private val TodayScoopThumbnailBoxSize = 48.dp
private val TodayScoopThumbnailCornerRadius = 12.dp
private val TodayScoopThumbnailImageSize = 32.dp
private val MoodCardWidth = 306.dp
private val MoodCardHeight = 377.dp
private val MoodPagerSpacing = 12.dp
private val MoodItemBoxSize = 117.dp
private val MoodItemImageSize = 85.dp
private val MoodItemListHorizontalPadding = 28.dp
private val MoodItemSpacing = 9.dp
private val MoodItemListBottomPadding = 20.dp
private const val MoodCardScrimStartFraction = 0.60f
private const val MoodCardScrimEndAlpha = 0.72f
private const val MoodItemBoxAlpha = 0.78f
private const val BannerGradientAlpha = 0.30f
private val StickerRecommendArrowContainerSize = 36.dp

private data class HomeBannerItem(
    val imageResId: Int,
    val gradientStartColor: Color,
    val gradientEndColor: Color,
)

private val HomeBanners: List<HomeBannerItem> = listOf(
    HomeBannerItem(
        imageResId = ResourceR.drawable.banner_christmas,
        gradientStartColor = Color(color = 0xFF93A8FF),
        gradientEndColor = Color(color = 0xFFD3E1D7),
    ),
    HomeBannerItem(
        imageResId = ResourceR.drawable.banner_goodbye,
        gradientStartColor = Color(color = 0xFFFE7C79),
        gradientEndColor = Color(color = 0xFFD3E1D7),
    ),
    HomeBannerItem(
        imageResId = ResourceR.drawable.banner_newyear,
        gradientStartColor = Color(color = 0xFF58C3FD),
        gradientEndColor = Color(color = 0xFFD3E1D7),
    ),
)

/**
 * 홈 탭 화면을 그린다.
 * 상단 브랜드 탑바는 고정되며, 그 아래 영역은 수직 스크롤이 가능하다.
 */
@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    onSearchClick: () -> Unit = {},
) {
    val pagerState = rememberPagerState(pageCount = { HomeBanners.size })
    val listState = rememberLazyListState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = ScoopColors.bgBase),
    ) {
        Box(
            modifier = Modifier
                .align(alignment = Alignment.TopEnd)
                .size(size = BannerGradientSize)
                .graphicsLayer {
                    val scrollOffset = if (listState.firstVisibleItemIndex == 0) {
                        listState.firstVisibleItemScrollOffset.toFloat()
                    } else {
                        size.height
                    }
                    translationY = -scrollOffset
                }
                .drawBehind {
                    val pagePosition =
                        (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                            .coerceIn(
                                minimumValue = 0f,
                                maximumValue = (HomeBanners.size - 1).toFloat()
                            )
                    val lowerIndex = floor(x = pagePosition).toInt()
                    val upperIndex =
                        (lowerIndex + 1).coerceAtMost(maximumValue = HomeBanners.lastIndex)
                    val fraction = pagePosition - lowerIndex

                    val startColor = colorLerp(
                        start = HomeBanners[lowerIndex].gradientStartColor,
                        stop = HomeBanners[upperIndex].gradientStartColor,
                        fraction = fraction,
                    )
                    val endColor = colorLerp(
                        start = HomeBanners[lowerIndex].gradientEndColor,
                        stop = HomeBanners[upperIndex].gradientEndColor,
                        fraction = fraction,
                    )

                    drawRect(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to startColor.copy(alpha = BannerGradientAlpha),
                                0.45f to endColor.copy(alpha = BannerGradientAlpha * 0.5f),
                                1.0f to Color.Transparent,
                            ),
                            center = Offset(x = size.width, y = 0f),
                            radius = size.minDimension,
                        ),
                    )
                },
        )

        Scaffold(
            topBar = {
                ScoopBrandTopBar(
                    onSearchClick = onSearchClick,
                    containerColor = Color.Transparent,
                )
            },
            containerColor = Color.Transparent,
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues = innerPadding),
                verticalArrangement = Arrangement.spacedBy(space = HomeSectionSpacing),
                contentPadding = PaddingValues(bottom = ScoopBottomBarDefaults.ReservedBottomSpace),
            ) {
                item(key = "banner") {
                    VerticalSpacer(height = ScoopSpacing.spacing16)
                    HomeBanner(pagerState = pagerState)
                }

                item(key = "today's scoop") {
                    TodayScoopSection(categories = uiState.todayScoopCategories)
                }

                item(key = "mood discovery") {
                    MoodDiscoverySection(categories = uiState.moodDiscoveryCategories)
                }

                item(key = "sticker recommend") {
                    StickerRecommendSection(images = uiState.stickerRecommendImages)
                }
            }
        }
    }
}

@Composable
private fun HomeBanner(pagerState: PagerState) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val endPadding = (maxWidth - ScoopLayout.screenPadding - BannerWidth)
                .coerceAtLeast(minimumValue = ScoopLayout.screenPadding)

            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(pageSize = BannerWidth),
                pageSpacing = BannerPageSpacing,
                contentPadding = PaddingValues(
                    start = ScoopLayout.screenPadding,
                    end = endPadding,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) { page ->
                val pageOffset = abs(
                    x = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction,
                ).coerceIn(minimumValue = 0f, maximumValue = 1f)
                val cardHeight = lerp(
                    start = BannerActiveHeight,
                    stop = BannerInactiveHeight,
                    fraction = pageOffset,
                )

                Box(
                    modifier = Modifier
                        .width(width = BannerWidth)
                        .height(height = BannerActiveHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = HomeBanners[page].imageResId),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(width = BannerWidth)
                            .height(height = cardHeight)
                            .clip(shape = ScoopShapes.card),
                    )
                }
            }
        }

        VerticalSpacer(height = BannerToIndicatorGap)

        HomeBannerIndicator(
            pageCount = HomeBanners.size,
            currentPage = pagerState.currentPage,
            currentPageOffsetFraction = pagerState.currentPageOffsetFraction,
        )
    }
}

@Composable
private fun HomeBannerIndicator(
    pageCount: Int,
    currentPage: Int,
    currentPageOffsetFraction: Float,
) {
    if (pageCount <= 0) return

    val progress = if (pageCount > 1) {
        ((currentPage + currentPageOffsetFraction) / (pageCount - 1))
            .coerceIn(minimumValue = 0f, maximumValue = 1f)
    } else {
        0f
    }
    val horizontalBias = floatLerp(start = -1f, stop = 1f, fraction = progress)

    Box(
        modifier = Modifier
            .width(width = IndicatorTrackWidth)
            .height(height = IndicatorHeight)
            .clip(shape = ScoopShapes.full)
            .background(color = ScoopColors.bgFill),
    ) {
        Box(
            modifier = Modifier
                .align(
                    alignment = BiasAlignment(
                        horizontalBias = horizontalBias,
                        verticalBias = 0f,
                    ),
                )
                .fillMaxWidth(fraction = 1f / pageCount)
                .fillMaxHeight()
                .clip(shape = ScoopShapes.full)
                .background(color = ScoopColors.textPrimary),
        )
    }
}

@Composable
private fun TodayScoopSection(categories: List<TodayScoopCategory>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScoopLayout.screenPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "오늘의 한 스쿱",
                color = ScoopColors.textPrimary,
                style = ScoopTypography.headline1,
            )

            Icon(
                painter = painterResource(id = ResourceR.drawable.ic_chevron_right),
                contentDescription = "더보기",
                modifier = Modifier.size(size = ScoopIconSize.size24),
                tint = ScoopColors.textPrimary,
            )
        }

        VerticalSpacer(height = ScoopSpacing.spacing16)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScoopLayout.screenPadding),
            verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing12),
        ) {
            categories.forEach { category ->
                TodayScoopCategoryRow(category = category)
            }
        }
    }
}

@Composable
private fun TodayScoopCategoryRow(category: TodayScoopCategory) {
    val thumbnailShape = RoundedCornerShape(size = TodayScoopThumbnailCornerRadius)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape = ScoopShapes.card)
            .background(color = ScoopColors.bgRaised)
            .padding(
                horizontal = ScoopSpacing.spacing16,
                vertical = ScoopSpacing.spacing12,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = category.keyword,
            color = ScoopColors.textSecondary,
            style = ScoopTypography.label2SemiBold,
            modifier = Modifier.weight(weight = 1f),
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            category.items.take(n = 3).forEach { item ->
                Box(
                    modifier = Modifier
                        .size(size = TodayScoopThumbnailBoxSize)
                        .clip(shape = thumbnailShape)
                        .background(color = ScoopColors.bgBase),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = item.imageResId),
                        contentDescription = item.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(size = TodayScoopThumbnailImageSize),
                    )
                }
            }
        }
    }
}

@Composable
private fun MoodDiscoverySection(categories: List<MoodDiscoveryCategory>) {
    if (categories.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { categories.size })
    val coroutineScope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "이 추구미는 어때요?",
            color = ScoopColors.textPrimary,
            style = ScoopTypography.headline1,
            modifier = Modifier.padding(horizontal = ScoopLayout.screenPadding),
        )

        VerticalSpacer(height = ScoopSpacing.spacing16)

        MoodDiscoveryChipRow(
            categories = categories,
            selectedIndex = pagerState.currentPage,
            onChipClick = { index ->
                coroutineScope.launch {
                    pagerState.animateScrollToPage(page = index)
                }
            },
        )

        VerticalSpacer(height = ScoopSpacing.spacing16)

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val endPadding = (maxWidth - ScoopLayout.screenPadding - MoodCardWidth)
                .coerceAtLeast(minimumValue = ScoopLayout.screenPadding)

            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(pageSize = MoodCardWidth),
                pageSpacing = MoodPagerSpacing,
                contentPadding = PaddingValues(
                    start = ScoopLayout.screenPadding,
                    end = endPadding,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) { page ->
                MoodDiscoveryCard(category = categories[page])
            }
        }
    }
}

@Composable
private fun MoodDiscoveryChipRow(
    categories: List<MoodDiscoveryCategory>,
    selectedIndex: Int,
    onChipClick: (Int) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = ScoopLayout.screenPadding),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
        modifier = Modifier.fillMaxWidth(),
    ) {
        itemsIndexed(
            items = categories,
            key = { _, category -> category.keyword },
        ) { index, category ->
            val isSelected = index == selectedIndex
            val interactionSource = remember { MutableInteractionSource() }
            val containerColor = if (isSelected) ScoopColors.brandDefault else ScoopColors.bgSurface
            val textColor = if (isSelected) ScoopColors.textOnBrand else ScoopColors.textTertiary

            Box(
                modifier = Modifier
                    .clip(shape = ScoopShapes.full)
                    .background(color = containerColor)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = { onChipClick(index) },
                    )
                    .padding(
                        horizontal = ScoopSpacing.spacing12,
                        vertical = ScoopSpacing.spacing8,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = category.keyword,
                    color = textColor,
                    style = ScoopTypography.headline2,
                )
            }
        }
    }
}

@Composable
private fun MoodDiscoveryCard(category: MoodDiscoveryCategory) {
    Box(
        modifier = Modifier
            .width(width = MoodCardWidth)
            .height(height = MoodCardHeight)
            .clip(shape = ScoopShapes.card),
    ) {
        Image(
            painter = painterResource(id = category.backgroundImageResId),
            contentDescription = category.keyword,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            MoodCardScrimStartFraction to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = MoodCardScrimEndAlpha),
                        ),
                    ),
                ),
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = MoodItemListHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(space = MoodItemSpacing),
            modifier = Modifier
                .align(alignment = Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = MoodItemListBottomPadding),
        ) {
            items(
                items = category.items,
                key = { item -> "${category.keyword}_${item.name}_${item.imageResId}" },
            ) { item ->
                Box(
                    modifier = Modifier
                        .size(size = MoodItemBoxSize)
                        .clip(shape = ScoopShapes.card)
                        .background(color = ScoopColors.overlayDimLight),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = item.imageResId),
                        contentDescription = item.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(size = MoodItemImageSize),
                    )
                }
            }
        }
    }
}

@Composable
private fun StickerRecommendSection(images: List<Int>) {
    if (images.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScoopLayout.screenPadding),
    ) {
        Text(
            text = "이런 순간, 이런 스티커 추천",
            color = ScoopColors.textPrimary,
            style = ScoopTypography.headline1
        )

        VerticalSpacer(height = ScoopSpacing.spacing16)

        // todo - grid 자체를 이미지로 넣어서 추후 별도 ui 구현 예정입니다..sorryㅜ
        images.getOrNull(index = 0)?.let { topImageResId ->
            Image(
                painter = painterResource(id = topImageResId),
                contentDescription = "grid top",
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(height = 432.dp),
            )
        }

        VerticalSpacer(height = ScoopSpacing.spacing24)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            images.getOrNull(index = 2)?.let { bannerImageResId ->
                Image(
                    painter = painterResource(id = bannerImageResId),
                    contentDescription = "banner scoop",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(height = 52.dp),
                )

                HorizontalSpacer(width = ScoopSpacing.spacing12)
            }

            Text(
                text = "스티커 한 스쿱이면\n밋밋하던 사진도 연말감성으로",
                color = ScoopColors.textPrimary,
                style = ScoopTypography.label1SemiBold,
                modifier = Modifier.weight(weight = 1f),
            )

            HorizontalSpacer(width = ScoopSpacing.spacing8)

            Box(
                modifier = Modifier
                    .size(size = StickerRecommendArrowContainerSize)
                    .clip(shape = ScoopShapes.full)
                    .background(color = ScoopColors.bgFill),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = ResourceR.drawable.ic_arrow_right),
                    contentDescription = "이동",
                    modifier = Modifier.size(size = ScoopIconSize.size24),
                    tint = Color.White,
                )
            }
        }

        VerticalSpacer(height = ScoopSpacing.spacing24)

        images.getOrNull(index = 1)?.let { bottomImageResId ->
            Image(
                painter = painterResource(id = bottomImageResId),
                contentDescription = "grid bottom",
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(height = 284.dp),
            )
        }
    }
}
