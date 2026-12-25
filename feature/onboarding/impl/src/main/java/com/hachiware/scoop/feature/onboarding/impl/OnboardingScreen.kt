package com.hachiware.scoop.feature.onboarding.impl

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopActionButtonSize
import com.hachiware.scoop.core.designsystem.component.ScoopPrimaryActionButton
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.feature.onboarding.impl.contract.OnboardingPage
import com.hachiware.scoop.feature.onboarding.impl.contract.OnboardingUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged

private const val LottieAspectRatio = 600f / 700f
private const val LottieWidthFraction = 0.76f
private val LottieMinWidth = 200.dp
private val LottieMaxWidth = 340.dp
private val LottieCardShape = RoundedCornerShape(size = ScoopRadius.radius24)
private val LottieVerticalPadding = ScoopSpacing.spacing24

private val HeaderTopSpacing = ScoopSpacing.spacing64
private val BottomButtonSpacing = ScoopSpacing.spacing40

private const val PageTransitionDurationMillis = 450
private const val HeaderFadeInDurationMillis = 300
private const val HeaderFadeOutDurationMillis = 200

private data class ResolvedLottieDimensions(
    val width: Dp,
    val height: Dp,
)

/**
 * 스플래시 이후 진입하는 온보딩 화면을 그린다.
 * 3개 페이지의 Lottie 애니메이션이 각 재생 시간(4.5초, 5.5초, 6.5초)에 맞춰
 * 오른쪽 방향으로 무한 순환하며 자동 전환되고, 수동 스와이프는 비활성화한다.
 */
@Composable
internal fun OnboardingScreen(
    uiState: OnboardingUiState,
    onPageChanged: (Int) -> Unit,
    onStartClick: () -> Unit,
) {
    val pageCount = uiState.pages.size
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { if (pageCount > 0) Int.MAX_VALUE else 0 },
    )
    // 3개 Lottie JSON을 화면 진입 시 한 번만 파싱해 무한 순환 중 재로딩을 방지한다.
    val compositions = uiState.pages.map { page ->
        rememberLottieComposition(
            spec = LottieCompositionSpec.RawRes(resId = page.lottieResId),
        ).value
    }

    val currentOnPageChanged by rememberUpdatedState(newValue = onPageChanged)

    LaunchedEffect(key1 = pagerState, key2 = pageCount) {
        if (pageCount <= 0) return@LaunchedEffect
        snapshotFlow { pagerState.currentPage % pageCount }
            .distinctUntilChanged()
            .collect { logicalIndex ->
                currentOnPageChanged(logicalIndex)
            }
    }

    val settledLogicalIndex = if (pageCount > 0) pagerState.settledPage % pageCount else 0
    val settledComposition = compositions.getOrNull(index = settledLogicalIndex)

    LaunchedEffect(
        key1 = pagerState.settledPage,
        key2 = settledComposition,
        key3 = pageCount,
    ) {
        if (pageCount <= 1 || settledComposition == null) return@LaunchedEffect
        val durationMillis = uiState.pages[settledLogicalIndex].durationMillis
        delay(timeMillis = durationMillis)
        val nextPage = pagerState.settledPage + 1
        if (nextPage < Int.MAX_VALUE) {
            pagerState.animateScrollToPage(
                page = nextPage,
                animationSpec = tween(durationMillis = PageTransitionDurationMillis),
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = ScoopColors.bgBase)
            .systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        VerticalSpacer(height = 88.dp)

        if (pageCount > 0) {
            OnboardingHeader(
                page = uiState.currentPage,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScoopLayout.screenPadding),
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(weight = 1f)
                .padding(vertical = LottieVerticalPadding),
            contentAlignment = Alignment.Center,
        ) {
            val dimensions = resolveLottieDimensions(
                availableWidth = maxWidth,
                availableHeight = maxHeight,
            )

            if (pageCount > 0 && dimensions.width > 0.dp && dimensions.height > 0.dp) {
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = false,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxSize(),
                ) { virtualPage ->
                    val logicalIndex = virtualPage % pageCount
                    val isActivePage = virtualPage == pagerState.settledPage

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        OnboardingLottiePage(
                            composition = compositions[logicalIndex],
                            isActive = isActivePage,
                            modifier = Modifier
                                .width(width = dimensions.width)
                                .height(height = dimensions.height)
                                .clip(shape = LottieCardShape),
                        )
                    }
                }
            }
        }

        ScoopPrimaryActionButton(
            text = "스쿱 시작하기",
            onClick = onStartClick,
            size = ScoopActionButtonSize.Medium,
            modifier = Modifier.padding(horizontal = ScoopLayout.screenPadding),
        )

        VerticalSpacer(height = BottomButtonSpacing)
    }
}

@Composable
private fun OnboardingHeader(
    page: OnboardingPage,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = page,
        transitionSpec = {
            fadeIn(animationSpec = tween(durationMillis = HeaderFadeInDurationMillis)) togetherWith
                fadeOut(animationSpec = tween(durationMillis = HeaderFadeOutDurationMillis))
        },
        modifier = modifier,
        label = "OnboardingHeaderText",
    ) { currentPage ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = currentPage.title,
                color = ScoopColors.textPrimary,
                style = ScoopTypography.title2,
                textAlign = TextAlign.Center,
            )
            VerticalSpacer(height = 10.dp)
            Text(
                text = currentPage.subtitle,
                color = ScoopColors.textTertiary,
                style = ScoopTypography.label1Medium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun OnboardingLottiePage(
    composition: LottieComposition?,
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val playback = rememberLottieAnimatable()

    LaunchedEffect(key1 = isActive, key2 = composition) {
        val loadedComposition = composition ?: return@LaunchedEffect
        if (isActive) {
            playback.animate(
                composition = loadedComposition,
                iterations = 1,
                initialProgress = 0f,
            )
        } else {
            playback.snapTo(
                composition = loadedComposition,
                progress = 0f,
            )
        }
    }

    LottieAnimation(
        composition = composition,
        progress = { playback.progress },
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

private fun resolveLottieDimensions(
    availableWidth: Dp,
    availableHeight: Dp,
): ResolvedLottieDimensions {
    if (availableWidth <= 0.dp || availableHeight <= 0.dp) {
        return ResolvedLottieDimensions(width = 0.dp, height = 0.dp)
    }

    val clampedMaxWidth = availableWidth.coerceAtMost(maximumValue = LottieMaxWidth)
    val clampedMinWidth = LottieMinWidth.coerceAtMost(maximumValue = clampedMaxWidth)
    val widthFromHorizontal = (availableWidth * LottieWidthFraction)
        .coerceIn(minimumValue = clampedMinWidth, maximumValue = clampedMaxWidth)
    val widthFromVertical = (availableHeight * LottieAspectRatio)
        .coerceAtLeast(minimumValue = 0.dp)

    val resolvedWidth = widthFromHorizontal
        .coerceAtMost(maximumValue = widthFromVertical)
        .coerceAtLeast(minimumValue = 0.dp)
    val resolvedHeight = resolvedWidth / LottieAspectRatio

    return ResolvedLottieDimensions(
        width = resolvedWidth,
        height = resolvedHeight,
    )
}
