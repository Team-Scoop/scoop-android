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
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp as floatLerp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopBrandTopBar
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.effect.ScoopBlur
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.core.ui.transition.BrandTopBarSharedKey
import com.hachiware.scoop.core.ui.transition.navSharedElement
import com.hachiware.scoop.feature.home.impl.component.CurrentTemplateLabel
import com.hachiware.scoop.feature.home.impl.component.HomeTemplateSelectorOverlay
import com.hachiware.scoop.feature.home.impl.component.templateLabelAccentPaletteFor
import com.hachiware.scoop.feature.home.impl.contract.HomeTemplateUiItem
import com.hachiware.scoop.feature.home.impl.contract.HomeUiState
import kotlinx.coroutines.launch
import kotlin.math.abs

private val IndicatorTrackWidth = 96.dp
private val IndicatorHeight = 3.dp
private val SwipeGuideArrowStep = 8.dp
private val SwipeGuideArrowSlideOffset = 6.dp
private val SwipeGuideArrowsAreaHeight = ScoopIconSize.size24 + SwipeGuideArrowStep * 2
private val CurrentTemplateTopGap = 16.dp
private val CurrentTemplateBottomGap = 30.dp
private val CurrentTemplateFallbackHeight = 44.dp
private val ScrollFadeOffsetBelowLabelBottom = 12.dp

/**
 * 홈 배너 페이저의 반응형 크기·비율 규격을 정의한다.
 * 가용 가로([widthFraction], [minWidth]..[maxWidth])와
 * 가용 세로([aspectRatio] 기반 역산) 중 더 제약이 큰 쪽에 맞춰 카드 크기를 계산한다.
 *
 * @property aspectRatio 활성 배너 카드의 가로/세로 비율 (기본값 `296f / 360f`).
 * @property widthFraction 가용 화면 가로 대비 활성 배너 폭 비율 (기본값 `0.79f`).
 * @property minWidth 배너 최소 가로 폭. 가용 영역이 더 작으면 가용 영역에 맞춘다.
 * @property maxWidth 대화면에서 배너가 과도하게 커지지 않도록 제한하는 최대 가로 폭.
 * @property inactiveHeightRatio 비활성(좌우) 배너의 활성 배너 대비 높이 비율 (기본값 `324f / 360f`).
 * @property pageSpacing 배너 카드 간 가로 간격.
 * @property inactiveDimAlpha 비활성 배너에 적용할 어두움 오버레이 최대 투명도.
 * @property indicatorTopGap 배너와 인디케이터 사이 세로 간격.
 * @property swipeGuideTopGap 인디케이터와 하단 스와이프 가이드 사이 세로 간격.
 * @property bottomMinSpacing 짧은 화면에서 하단 가이드와 바텀 바 사이에 확보할 최소 여백.
 */
@Immutable
internal data class HomeBannerLayoutSpec(
    val aspectRatio: Float = 296f / 360f,
    val widthFraction: Float = 0.79f,
    val minWidth: Dp = 200.dp,
    val maxWidth: Dp = 360.dp,
    val inactiveHeightRatio: Float = 324f / 360f,
    val pageSpacing: Dp = 12.dp,
    val inactiveDimAlpha: Float = 0.45f,
    val indicatorTopGap: Dp = 20.dp,
    val swipeGuideTopGap: Dp = 36.dp,
    val bottomMinSpacing: Dp = 8.dp,
)

private data class ResolvedBannerDimensions(
    val width: Dp,
    val activeHeight: Dp,
    val inactiveHeight: Dp,
)

private val PullUpTriggerThreshold = 120.dp
private val PullDownTriggerThreshold = 96.dp
private val MaxRawPullDistance = 220.dp
private val MaxVisualPullOffset = 96.dp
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

/**
 * 홈 탭 화면을 그린다.
 * 상단 브랜드 탑바와 '현재 템플릿 표출 영역'은 고정되며,
 * 좌우 스와이프로 현재 템플릿 내 아이템을 탐색하고 상하 스와이프로 이전·다음 템플릿 섹션으로 이동한다.
 */
@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    onMyPageClick: () -> Unit,
    onSwipeUpTrigger: () -> Unit = {},
    onSwipeDownTrigger: () -> Unit = {},
    onTemplateLabelClick: () -> Unit = {},
    onDismissTemplateSelector: () -> Unit = {},
    onToggleTemplateSelectorSection: (Int) -> Unit = {},
    onConfirmTemplateSelection: () -> Unit = {},
    onBannerClick: (Long, String, String, String) -> Unit = { _, _, _, _ -> },
    bannerLayoutSpec: HomeBannerLayoutSpec = HomeBannerLayoutSpec(),
) {
    BackHandler(
        enabled = uiState.isTemplateSelectorVisible,
        onBack = onDismissTemplateSelector,
    )

    val sectionCount = uiState.templateSections.size
    val pagerStates = List(size = sectionCount) { sectionIndex ->
        rememberPagerState(pageCount = { uiState.templateSections[sectionIndex].templates.size })
    }

    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val currentHasNextSection by rememberUpdatedState(newValue = uiState.hasNextSection)
    val currentHasPreviousSection by rememberUpdatedState(newValue = uiState.hasPreviousSection)
    val currentOnSwipeUpTrigger by rememberUpdatedState(newValue = onSwipeUpTrigger)
    val currentOnSwipeDownTrigger by rememberUpdatedState(newValue = onSwipeDownTrigger)

    val pullUpTriggerThresholdPx = with(receiver = density) { PullUpTriggerThreshold.toPx() }
    val pullDownTriggerThresholdPx = with(receiver = density) { PullDownTriggerThreshold.toPx() }
    val maxRawPullDistancePx = with(receiver = density) { MaxRawPullDistance.toPx() }
    val maxVisualPullOffsetPx = with(receiver = density) { MaxVisualPullOffset.toPx() }
    val boundaryMaxVisualPullOffsetPx = with(receiver = density) { BoundaryMaxVisualPullOffset.toPx() }

    // 양수(> 0): 아래→위 당김(다음 섹션), 음수(< 0): 위→아래 당김(이전 섹션)
    val rawPullDistancePx = remember { Animatable(initialValue = 0f) }
    var dragAccumulatorPx by remember { mutableFloatStateOf(value = 0f) }

    val pullUpProgress = if (uiState.hasNextSection) {
        (rawPullDistancePx.value / pullUpTriggerThresholdPx)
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
    val activeTriggerThresholdPx = if (rawPullDistancePx.value >= 0f) {
        pullUpTriggerThresholdPx
    } else {
        pullDownTriggerThresholdPx
    }
    val visualPullOffsetPx = calculateSignedDampedPullOffset(
        rawDistancePx = rawPullDistancePx.value,
        maxVisualOffsetPx = activeMaxVisualPullOffsetPx,
        dampingReferencePx = activeTriggerThresholdPx * activeDampingMultiplier,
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
        Scaffold(
            topBar = {
                ScoopBrandTopBar(
                    actionIcon = ResourceR.drawable.ic_person,
                    actionDescription = "마이페이지",
                    onActionClick = onMyPageClick,
                    containerColor = Color.Transparent,
                    modifier = Modifier
                        .navSharedElement(key = BrandTopBarSharedKey)
                        .graphicsLayer {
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
                        .pointerInput(key1 = density) {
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

                                    val triggerNext = pulledDistance >= pullUpTriggerThresholdPx &&
                                        currentHasNextSection
                                    val triggerPrevious = pulledDistance <= -pullDownTriggerThresholdPx &&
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
                            val section = uiState.templateSections[sectionIndex]
                            val showSwipeUpGuide = sectionIndex < uiState.templateSections.lastIndex
                            val sectionPagerState = pagerStates[sectionIndex]
                            val sectionTemplates = section.templates

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(
                                        top = CurrentTemplateTopGap +
                                            currentTemplateHeightDp +
                                            CurrentTemplateBottomGap,
                                        bottom = bannerLayoutSpec.bottomMinSpacing,
                                    ),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                HomeBannerPager(
                                    pagerState = sectionPagerState,
                                    templates = sectionTemplates,
                                    layoutSpec = bannerLayoutSpec,
                                    onBannerClick = { template ->
                                        val sectionKeyword = template.templateMood?.label ?: section.title
                                        onBannerClick(
                                            template.id,
                                            sectionKeyword,
                                            template.name,
                                            template.templateUrl,
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(weight = 1f, fill = false),
                                )

                                VerticalSpacer(height = bannerLayoutSpec.indicatorTopGap)

                                HomeBannerIndicator(
                                    pageCount = sectionTemplates.size,
                                    currentPage = sectionPagerState.currentPage,
                                    currentPageOffsetFraction = sectionPagerState.currentPageOffsetFraction,
                                )

                                VerticalSpacer(height = bannerLayoutSpec.swipeGuideTopGap)

                                HomeSwipeUpGuide(
                                    pullProgress = pullUpProgress,
                                    visible = showSwipeUpGuide,
                                )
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

private fun resolveBannerDimensions(
    availableWidth: Dp,
    availableHeight: Dp,
    spec: HomeBannerLayoutSpec,
): ResolvedBannerDimensions {
    if (availableWidth <= 0.dp || availableHeight <= 0.dp || spec.aspectRatio <= 0f) {
        return ResolvedBannerDimensions(
            width = 0.dp,
            activeHeight = 0.dp,
            inactiveHeight = 0.dp,
        )
    }

    val clampedMaxWidth = availableWidth.coerceAtMost(maximumValue = spec.maxWidth)
    val clampedMinWidth = spec.minWidth.coerceAtMost(maximumValue = clampedMaxWidth)
    val widthFromHorizontal = (availableWidth * spec.widthFraction)
        .coerceIn(minimumValue = clampedMinWidth, maximumValue = clampedMaxWidth)
    val widthFromVertical = (availableHeight * spec.aspectRatio)
        .coerceAtLeast(minimumValue = 0.dp)

    val resolvedWidth = widthFromHorizontal
        .coerceAtMost(maximumValue = widthFromVertical)
        .coerceAtLeast(minimumValue = 0.dp)
    val activeHeight = resolvedWidth / spec.aspectRatio
    val inactiveHeight = activeHeight * spec.inactiveHeightRatio.coerceIn(
        minimumValue = 0f,
        maximumValue = 1f,
    )

    return ResolvedBannerDimensions(
        width = resolvedWidth,
        activeHeight = activeHeight,
        inactiveHeight = inactiveHeight,
    )
}

@Composable
private fun HomeBannerPager(
    pagerState: PagerState,
    templates: List<HomeTemplateUiItem>,
    layoutSpec: HomeBannerLayoutSpec,
    modifier: Modifier = Modifier,
    onBannerClick: (HomeTemplateUiItem) -> Unit = {},
) {
    val context = LocalContext.current

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter,
    ) {
        val dimensions = resolveBannerDimensions(
            availableWidth = maxWidth,
            availableHeight = maxHeight,
            spec = layoutSpec,
        )
        if (dimensions.width <= 0.dp || dimensions.activeHeight <= 0.dp) {
            return@BoxWithConstraints
        }

        if (templates.isEmpty()) {
            Box(
                modifier = Modifier
                    .width(width = dimensions.width)
                    .height(height = dimensions.activeHeight)
                    .clip(shape = ScoopShapes.card)
                    .background(color = ScoopColors.bgSurface),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "준비 중인 템플릿이에요",
                    color = ScoopColors.textTertiary,
                    style = ScoopTypography.body3,
                )
            }
            return@BoxWithConstraints
        }

        val horizontalPadding = ((maxWidth - dimensions.width) / 2)
            .coerceAtLeast(minimumValue = 0.dp)

        HorizontalPager(
            state = pagerState,
            pageSize = PageSize.Fixed(pageSize = dimensions.width),
            pageSpacing = layoutSpec.pageSpacing,
            snapPosition = SnapPosition.Center,
            contentPadding = PaddingValues(horizontal = horizontalPadding),
            key = { page -> templates.getOrNull(index = page)?.id ?: page },
            modifier = Modifier
                .fillMaxWidth()
                .height(height = dimensions.activeHeight),
        ) { page ->
            val template = templates.getOrNull(index = page) ?: return@HorizontalPager
            val pageOffset = abs(
                x = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction,
            ).coerceIn(minimumValue = 0f, maximumValue = 1f)
            val cardHeight = lerp(
                start = dimensions.activeHeight,
                stop = dimensions.inactiveHeight,
                fraction = pageOffset,
            )
            val bannerInteractionSource = remember { MutableInteractionSource() }
            val imageRequest = remember(key1 = template.templateUrl) {
                ImageRequest.Builder(context = context)
                    .data(data = template.templateUrl)
                    .crossfade(enable = true)
                    .build()
            }

            Box(
                modifier = Modifier
                    .width(width = dimensions.width)
                    .height(height = dimensions.activeHeight),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(width = dimensions.width)
                        .height(height = cardHeight)
                        .clip(shape = ScoopShapes.card)
                        .background(color = ScoopColors.bgSurface)
                        .clickable(
                            interactionSource = bannerInteractionSource,
                            indication = null,
                            role = Role.Button,
                            onClick = { onBannerClick(template) },
                        ),
                ) {
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = template.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (pageOffset > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    color = Color.Black.copy(
                                        alpha = pageOffset * layoutSpec.inactiveDimAlpha,
                                    ),
                                ),
                        )
                    }
                }
            }
        }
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
private fun HomeSwipeUpGuide(
    pullProgress: Float,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val secondArrowFraction = (
        (pullProgress - SecondArrowStartProgress) /
            (SecondArrowEndProgress - SecondArrowStartProgress)
        ).coerceIn(minimumValue = 0f, maximumValue = 1f)
    val thirdArrowFraction = (
        (pullProgress - ThirdArrowStartProgress) /
            (ThirdArrowEndProgress - ThirdArrowStartProgress)
        ).coerceIn(minimumValue = 0f, maximumValue = 1f)

    val visibilityModifier = if (visible) {
        Modifier
    } else {
        Modifier
            .graphicsLayer { alpha = 0f }
            .clearAndSetSemantics {}
    }

    Column(
        modifier = modifier.then(other = visibilityModifier),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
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
