package com.hachiware.scoop.feature.home.impl

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as colorLerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp as floatLerp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopBrandTopBar
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.effect.ScoopBlur
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.feature.home.impl.component.CurrentTemplateLabel
import com.hachiware.scoop.feature.home.impl.component.HomeTemplateSelectorOverlay
import com.hachiware.scoop.feature.home.impl.component.templateLabelAccentPaletteFor
import com.hachiware.scoop.feature.home.impl.contract.HomeUiState
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.floor

private val BannerWidth = 296.dp
private val BannerActiveHeight = 360.dp
private val BannerInactiveHeight = 324.dp
private val BannerPageSpacing = 12.dp
private const val BannerInactiveDimAlpha = 0.45f
private val BannerToIndicatorGap = 20.dp
private val IndicatorTrackWidth = 96.dp
private val IndicatorHeight = 3.dp
private val IndicatorToSwipeGuideGap = 36.dp
private val SwipeGuideArrowStep = 8.dp
private val SwipeGuideArrowSlideOffset = 6.dp
private val SwipeGuideArrowsAreaHeight = ScoopIconSize.size24 + SwipeGuideArrowStep * 2
private val BannerGradientSize = 300.dp
private val CurrentTemplateTopGap = 16.dp
private val CurrentTemplateBottomGap = 30.dp
private val CurrentTemplateFallbackHeight = 44.dp
private val ScrollFadeOffsetBelowLabelBottom = 12.dp
private const val BannerGradientAlpha = 0.30f

private val PullTriggerThreshold = 96.dp
private val MaxRawPullDistance = 180.dp
private val MaxVisualPullOffset = 64.dp
private val BoundaryMaxVisualPullOffset = 20.dp
private const val PullDampingMultiplier = 1.4f
private const val BoundaryPullDampingMultiplier = 2.4f
private const val SecondArrowStartProgress = 0.25f
private const val SecondArrowEndProgress = 0.60f
private const val ThirdArrowStartProgress = 0.60f
private const val ThirdArrowEndProgress = 1.00f
private const val SectionTransitionMillis = 280
private const val LabelColorAnimationMillis = 240
private const val TemplateSelectorOverlayFadeMillis = 200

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

private val ReversedHomeBanners: List<HomeBannerItem> = HomeBanners.reversed()

private fun bannersForSection(sectionIndex: Int): List<HomeBannerItem> =
    if ((sectionIndex + 1) % 2 == 0) ReversedHomeBanners else HomeBanners

/**
 * 홈 탭 화면을 그린다.
 * 상단 브랜드 탑바와 '현재 템플릿 표출 영역'은 고정되며,
 * 좌우 스와이프로 현재 템플릿 내 아이템을 탐색하고 상하 스와이프로 이전·다음 템플릿 섹션으로 이동한다.
 */
@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    onSearchClick: () -> Unit = {},
    onSwipeUpTrigger: () -> Unit = {},
    onSwipeDownTrigger: () -> Unit = {},
    onTemplateLabelClick: () -> Unit = {},
    onDismissTemplateSelector: () -> Unit = {},
    onToggleTemplateSelectorSection: (Int) -> Unit = {},
    onConfirmTemplateSelection: () -> Unit = {},
    onBannerClick: (String, Int) -> Unit = { _, _ -> },
) {
    BackHandler(
        enabled = uiState.isTemplateSelectorVisible,
        onBack = onDismissTemplateSelector,
    )

    val sectionCount = uiState.templateSections.size
    val pagerStates = List(size = sectionCount) {
        rememberPagerState(pageCount = { HomeBanners.size })
    }
    val activePagerState = pagerStates[uiState.currentSectionIndex]
    val activeBanners = bannersForSection(sectionIndex = uiState.currentSectionIndex)

    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val currentHasNextSection by rememberUpdatedState(newValue = uiState.hasNextSection)
    val currentHasPreviousSection by rememberUpdatedState(newValue = uiState.hasPreviousSection)
    val currentOnSwipeUpTrigger by rememberUpdatedState(newValue = onSwipeUpTrigger)
    val currentOnSwipeDownTrigger by rememberUpdatedState(newValue = onSwipeDownTrigger)

    val pullTriggerThresholdPx = with(receiver = density) { PullTriggerThreshold.toPx() }
    val maxRawPullDistancePx = with(receiver = density) { MaxRawPullDistance.toPx() }
    val maxVisualPullOffsetPx = with(receiver = density) { MaxVisualPullOffset.toPx() }
    val boundaryMaxVisualPullOffsetPx = with(receiver = density) { BoundaryMaxVisualPullOffset.toPx() }

    // 양수(> 0): 아래→위 당김(다음 섹션), 음수(< 0): 위→아래 당김(이전 섹션)
    val rawPullDistancePx = remember { Animatable(initialValue = 0f) }
    var dragAccumulatorPx by remember { mutableFloatStateOf(value = 0f) }

    val pullUpProgress = if (uiState.hasNextSection) {
        (rawPullDistancePx.value / pullTriggerThresholdPx)
            .coerceIn(minimumValue = 0f, maximumValue = 1f)
    } else {
        0f
    }
    val isBoundaryOverscroll = (rawPullDistancePx.value > 0f && !uiState.hasNextSection) ||
        (rawPullDistancePx.value < 0f && !uiState.hasPreviousSection)
    val activeMaxVisualPullOffsetPx = if (isBoundaryOverscroll) {
        boundaryMaxVisualPullOffsetPx
    } else {
        maxVisualPullOffsetPx
    }
    val activeDampingMultiplier = if (isBoundaryOverscroll) {
        BoundaryPullDampingMultiplier
    } else {
        PullDampingMultiplier
    }
    val visualPullOffsetPx = calculateSignedDampedPullOffset(
        rawDistancePx = rawPullDistancePx.value,
        maxVisualOffsetPx = activeMaxVisualPullOffsetPx,
        dampingReferencePx = pullTriggerThresholdPx * activeDampingMultiplier,
    )

    val targetPalette = templateLabelAccentPaletteFor(sectionIndex = uiState.currentSectionIndex)
    val animatedLabelContainerColor by animateColorAsState(
        targetValue = targetPalette.containerColor,
        animationSpec = tween(durationMillis = LabelColorAnimationMillis),
        label = "LabelContainerColor",
    )
    val animatedLabelFoldColor by animateColorAsState(
        targetValue = targetPalette.foldColor,
        animationSpec = tween(durationMillis = LabelColorAnimationMillis),
        label = "LabelFoldColor",
    )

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
                    translationY = -visualPullOffsetPx.coerceAtLeast(minimumValue = 0f)
                }
                .drawBehind {
                    val pagePosition =
                        (activePagerState.currentPage + activePagerState.currentPageOffsetFraction)
                            .coerceIn(
                                minimumValue = 0f,
                                maximumValue = (activeBanners.size - 1).toFloat(),
                            )
                    val lowerIndex = floor(x = pagePosition).toInt()
                    val upperIndex =
                        (lowerIndex + 1).coerceAtMost(maximumValue = activeBanners.lastIndex)
                    val fraction = pagePosition - lowerIndex

                    val startColor = colorLerp(
                        start = activeBanners[lowerIndex].gradientStartColor,
                        stop = activeBanners[upperIndex].gradientStartColor,
                        fraction = fraction,
                    )
                    val endColor = colorLerp(
                        start = activeBanners[lowerIndex].gradientEndColor,
                        stop = activeBanners[upperIndex].gradientEndColor,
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
                    modifier = Modifier.graphicsLayer {
                        alpha = if (uiState.isTemplateSelectorVisible) 0f else 1f
                    },
                )
            },
            containerColor = Color.Transparent,
        ) { innerPadding ->
            var currentTemplateHeightPx by remember { mutableIntStateOf(value = 0) }
            val currentTemplateHeightDp = if (currentTemplateHeightPx > 0) {
                with(receiver = density) { currentTemplateHeightPx.toDp() }
            } else {
                CurrentTemplateFallbackHeight
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues = innerPadding),
            ) {
                val contentBlurModifier = if (uiState.isTemplateSelectorVisible) {
                    Modifier.blur(radius = ScoopBlur.blur10)
                } else {
                    Modifier
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = ScoopBottomBarDefaults.ReservedBottomSpace)
                        .then(other = contentBlurModifier)
                        .pointerInput(
                            key1 = pullTriggerThresholdPx,
                            key2 = maxRawPullDistancePx,
                        ) {
                            detectVerticalDragGestures(
                                onDragStart = {
                                    dragAccumulatorPx = rawPullDistancePx.value
                                },
                                onVerticalDrag = { _, dragAmount ->
                                    // 아래→위(dragAmount < 0): 양수 증가, 위→아래(dragAmount > 0): 음수 감소
                                    val nextDistance = (dragAccumulatorPx - dragAmount)
                                        .coerceIn(
                                            minimumValue = -maxRawPullDistancePx,
                                            maximumValue = maxRawPullDistancePx,
                                        )
                                    dragAccumulatorPx = nextDistance
                                    coroutineScope.launch {
                                        rawPullDistancePx.snapTo(targetValue = nextDistance)
                                    }
                                },
                                onDragEnd = {
                                    val pulledDistance = dragAccumulatorPx
                                    dragAccumulatorPx = 0f

                                    val triggerNext = pulledDistance >= pullTriggerThresholdPx &&
                                        currentHasNextSection
                                    val triggerPrevious = pulledDistance <= -pullTriggerThresholdPx &&
                                        currentHasPreviousSection

                                    if (triggerNext) {
                                        coroutineScope.launch {
                                            rawPullDistancePx.snapTo(targetValue = 0f)
                                        }
                                        currentOnSwipeUpTrigger()
                                    } else if (triggerPrevious) {
                                        coroutineScope.launch {
                                            rawPullDistancePx.snapTo(targetValue = 0f)
                                        }
                                        currentOnSwipeDownTrigger()
                                    } else {
                                        coroutineScope.launch {
                                            rawPullDistancePx.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                                    stiffness = Spring.StiffnessMediumLow,
                                                ),
                                            )
                                        }
                                    }
                                },
                                onDragCancel = {
                                    dragAccumulatorPx = 0f
                                    coroutineScope.launch {
                                        rawPullDistancePx.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioNoBouncy,
                                                stiffness = Spring.StiffnessMediumLow,
                                            ),
                                        )
                                    }
                                },
                            )
                        },
                ) {
                    // 당겨 올려진 콘텐츠가 '현재 템플릿 표출 영역' 아래 페이드 지점을 지나며 자연스럽게 어두워진다.
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                compositingStrategy = CompositingStrategy.Offscreen
                            }
                            .drawWithContent {
                                drawContent()
                                val labelHeightPx = if (currentTemplateHeightPx > 0) {
                                    currentTemplateHeightPx.toFloat()
                                } else {
                                    CurrentTemplateFallbackHeight.toPx()
                                }
                                val fadeEndY = (
                                    CurrentTemplateTopGap.toPx() +
                                        labelHeightPx +
                                        ScrollFadeOffsetBelowLabelBottom.toPx()
                                    ).coerceAtLeast(minimumValue = 0f)
                                if (fadeEndY > 0f && size.height > 0f) {
                                    val fadeEndFraction = (fadeEndY / size.height)
                                        .coerceIn(minimumValue = 0f, maximumValue = 1f)
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0.0f to Color.Transparent,
                                                fadeEndFraction to Color.Black,
                                                1.0f to Color.Black,
                                            ),
                                        ),
                                        blendMode = BlendMode.DstIn,
                                    )
                                }
                            },
                    ) {
                        AnimatedContent(
                            targetState = uiState.currentSectionIndex,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    translationY = -visualPullOffsetPx
                                },
                            transitionSpec = {
                                val movingForward = targetState > initialState
                                val enterOffset: (Int) -> Int = { fullHeight ->
                                    if (movingForward) fullHeight / 3 else -fullHeight / 3
                                }
                                val exitOffset: (Int) -> Int = { fullHeight ->
                                    if (movingForward) -fullHeight / 3 else fullHeight / 3
                                }
                                val enter = slideInVertically(
                                    animationSpec = tween(durationMillis = SectionTransitionMillis),
                                    initialOffsetY = enterOffset,
                                ) + fadeIn(
                                    animationSpec = tween(durationMillis = SectionTransitionMillis),
                                )
                                val exit = slideOutVertically(
                                    animationSpec = tween(durationMillis = SectionTransitionMillis),
                                    targetOffsetY = exitOffset,
                                ) + fadeOut(
                                    animationSpec = tween(durationMillis = SectionTransitionMillis),
                                )
                                enter togetherWith exit
                            },
                            label = "HomeTemplateSectionContent",
                        ) { sectionIndex ->
                            val showSwipeUpGuide = sectionIndex < uiState.templateSections.lastIndex

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(
                                        top = CurrentTemplateTopGap +
                                            currentTemplateHeightDp +
                                            CurrentTemplateBottomGap,
                                    ),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                HomeBanner(
                                    pagerState = pagerStates[sectionIndex],
                                    banners = bannersForSection(sectionIndex = sectionIndex),
                                    onBannerClick = { imageResId ->
                                        val sectionKeyword = uiState.templateSections[sectionIndex].title
                                        onBannerClick(sectionKeyword, imageResId)
                                    },
                                )

                                if (showSwipeUpGuide) {
                                    VerticalSpacer(height = IndicatorToSwipeGuideGap)
                                    HomeSwipeUpGuide(pullProgress = pullUpProgress)
                                }
                            }
                        }
                    }

                    val labelInteractionSource = remember { MutableInteractionSource() }
                    CurrentTemplateLabel(
                        text = uiState.currentSection.title,
                        containerColor = animatedLabelContainerColor,
                        foldColor = animatedLabelFoldColor,
                        modifier = Modifier
                            .align(alignment = Alignment.TopStart)
                            .padding(top = CurrentTemplateTopGap)
                            .onSizeChanged { size -> currentTemplateHeightPx = size.height }
                            .clickable(
                                interactionSource = labelInteractionSource,
                                indication = null,
                                role = Role.Button,
                                onClick = onTemplateLabelClick,
                            ),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = uiState.isTemplateSelectorVisible,
            enter = fadeIn(
                animationSpec = tween(durationMillis = TemplateSelectorOverlayFadeMillis),
            ),
            exit = fadeOut(
                animationSpec = tween(durationMillis = TemplateSelectorOverlayFadeMillis),
            ),
        ) {
            HomeTemplateSelectorOverlay(
                templateSections = uiState.templateSections,
                selectedSectionIndex = uiState.pendingSelectedSectionIndex,
                onSectionClick = onToggleTemplateSelectorSection,
                onConfirmClick = onConfirmTemplateSelection,
            )
        }
    }
}

private fun calculateSignedDampedPullOffset(
    rawDistancePx: Float,
    maxVisualOffsetPx: Float,
    dampingReferencePx: Float,
): Float {
    if (rawDistancePx == 0f || dampingReferencePx <= 0f) return 0f
    val absDistance = abs(x = rawDistancePx)
    val dampedMagnitude = maxVisualOffsetPx * (absDistance / (absDistance + dampingReferencePx))
    return if (rawDistancePx > 0f) dampedMagnitude else -dampedMagnitude
}

@Composable
private fun HomeBanner(
    pagerState: PagerState,
    banners: List<HomeBannerItem>,
    onBannerClick: (Int) -> Unit = {},
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val horizontalPadding = ((maxWidth - BannerWidth) / 2)
                .coerceAtLeast(minimumValue = 0.dp)

            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(pageSize = BannerWidth),
                pageSpacing = BannerPageSpacing,
                snapPosition = SnapPosition.Center,
                contentPadding = PaddingValues(horizontal = horizontalPadding),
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
                val bannerInteractionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .width(width = BannerWidth)
                        .height(height = BannerActiveHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(width = BannerWidth)
                            .height(height = cardHeight)
                            .clip(shape = ScoopShapes.card)
                            .clickable(
                                interactionSource = bannerInteractionSource,
                                indication = null,
                                role = Role.Button,
                                onClick = { onBannerClick(banners[page].imageResId) },
                            ),
                    ) {
                        Image(
                            painter = painterResource(id = banners[page].imageResId),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (pageOffset > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        color = Color.Black.copy(
                                            alpha = pageOffset * BannerInactiveDimAlpha,
                                        ),
                                    ),
                            )
                        }
                    }
                }
            }
        }

        VerticalSpacer(height = BannerToIndicatorGap)

        HomeBannerIndicator(
            pageCount = banners.size,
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

/**
 * 배너 하단의 스와이프 안내 문구와 당김 진행률([pullProgress])에 따라
 * 1개에서 3개로 늘어나는 아래 방향 화살표를 그린다.
 */
@Composable
private fun HomeSwipeUpGuide(pullProgress: Float) {
    val secondArrowFraction = (
        (pullProgress - SecondArrowStartProgress) /
            (SecondArrowEndProgress - SecondArrowStartProgress)
        ).coerceIn(minimumValue = 0f, maximumValue = 1f)
    val thirdArrowFraction = (
        (pullProgress - ThirdArrowStartProgress) /
            (ThirdArrowEndProgress - ThirdArrowStartProgress)
        ).coerceIn(minimumValue = 0f, maximumValue = 1f)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "주제별로 더 보려면 스와이프",
            color = ScoopColors.textTertiary,
            style = ScoopTypography.body3,
        )

        Box(
            modifier = Modifier
                .width(width = ScoopIconSize.size24)
                .height(height = SwipeGuideArrowsAreaHeight),
            contentAlignment = Alignment.TopCenter,
        ) {
            SwipeDownChevron(
                alpha = 1f,
                modifier = Modifier.offset(y = 0.dp),
            )
            SwipeDownChevron(
                alpha = secondArrowFraction,
                modifier = Modifier.offset(
                    y = SwipeGuideArrowStep - SwipeGuideArrowSlideOffset * (1f - secondArrowFraction),
                ),
            )
            SwipeDownChevron(
                alpha = thirdArrowFraction,
                modifier = Modifier.offset(
                    y = SwipeGuideArrowStep * 2 - SwipeGuideArrowSlideOffset * (1f - thirdArrowFraction),
                ),
            )
        }
    }
}

@Composable
private fun SwipeDownChevron(
    alpha: Float,
    modifier: Modifier = Modifier,
) {
    Icon(
        painter = painterResource(id = ResourceR.drawable.ic_chevron_right),
        contentDescription = null,
        modifier = modifier
            .size(size = ScoopIconSize.size24)
            .graphicsLayer {
                this.alpha = alpha
                rotationZ = 90f
            },
        tint = ScoopColors.textTertiary,
    )
}
