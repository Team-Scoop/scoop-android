package com.hachiware.scoop.feature.sticker.impl.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp as floatLerp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.domain.template.model.TemplateCategory
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * 시계형 카테고리 휠의 비율과 치수를 한곳에서 관리하는 설정 객체.
 */
@Immutable
internal data class StickerWheelConfig(
    // 7개 요소(가운데 ±3칸)가 TopBar~BottomBar 사이에 잘리지 않고 들어오는 각도 (3 * 13° = ±39°)
    val stepDegrees: Float = 13f,
    val visibleSideCount: Float = 3.5f,
    val baseImageSize: Dp = 46.dp,
    val centerImageSize: Dp = 50.dp,
    val stepImageSizeDelta: Dp = 2.dp,
    val flatCenterStepCount: Float = 1f,
    val maxStepForSizeDecay: Float = 2f,
    val sideImageMinAlpha: Float = 0.40f,
    val imageShift: Dp = 22.dp,
    val centerImageShift: Dp = 48.dp,
    val centerImageTilts: FloatArray = floatArrayOf(-8f, 4f, -6f),
    val labelGap: Dp = 24.dp,
    val labelAreaWidth: Dp = 138.dp,
    val highlightHeight: Dp = 42.dp,
    // 가운데에서 왼쪽으로 넓게 펼쳐지고 회전한 이미지가 Offscreen 버퍼에서 잘리지 않도록 좌우 여유 영역 확보
    val imageOverflowPadding: Dp = 80.dp,
    val imageTrailingOverflowPadding: Dp = 16.dp,
    val rowHeight: Dp = 84.dp,
    val pivotRadius: Dp = 180.dp,
    val endPadding: Dp = 0.dp,
) {
    val imagesGroupWidth: Dp = baseImageSize + imageShift * 2
    val itemWidth: Dp = imagesGroupWidth + labelGap + labelAreaWidth
    val layerWidth: Dp = itemWidth + imageOverflowPadding
    val slotHeight: Dp = (pivotRadius + labelAreaWidth / 2) * (stepDegrees * PI.toFloat() / 180f)
    val pivotFractionX: Float = (layerWidth + pivotRadius).value / layerWidth.value
}

private val DefaultStickerWheelConfig = StickerWheelConfig()
private const val CenterClickThreshold = 0.5f

/**
 * 우측 회전 중심을 기준으로 호를 그리며 무한 순환 스크롤되는 시계형 스티커 카테고리 휠.
 *
 * 스크롤 오프셋 읽기를 [graphicsLayer], [drawBehind], [BasicText]의 `color` 람다 등
 * draw 단계에만 국한해 스크롤 중 불필요한 recomposition 없이 동작한다.
 */
@Composable
internal fun StickerCategoryWheel(
    categories: List<TemplateCategory>,
    initialIndex: Int,
    onCategoryFocused: (Int) -> Unit,
    onCategoryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    config: StickerWheelConfig = DefaultStickerWheelConfig,
) {
    if (categories.isEmpty()) return

    val safeInitialIndex = initialIndex.coerceIn(minimumValue = 0, maximumValue = categories.lastIndex)
    var viewportHeightPx by remember { mutableIntStateOf(value = 0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { size -> viewportHeightPx = size.height },
    ) {
        // 선택 영역 고정 브랜드 하이라이트 알약 (우측 끝에 밀착)
        Box(
            modifier = Modifier
                .align(alignment = Alignment.CenterEnd)
                .padding(end = config.endPadding)
                .size(width = config.labelAreaWidth, height = config.highlightHeight)
                .background(
                    color = ScoopColors.brandDefault,
                    shape = RoundedCornerShape(
                        topStart = ScoopRadius.radiusPill,
                        bottomStart = ScoopRadius.radiusPill,
                    ),
                ),
        )

        // 뷰포트 높이가 확정된 뒤 LazyColumn을 생성해야 verticalPadding과 함께 초기 항목이 정확히 가운데에 배치된다.
        if (viewportHeightPx > 0) {
            StickerCategoryWheelContent(
                categories = categories,
                initialIndex = safeInitialIndex,
                viewportHeightPx = viewportHeightPx,
                onCategoryFocused = onCategoryFocused,
                onCategoryClick = onCategoryClick,
                config = config,
            )
        }
    }
}

@Composable
private fun StickerCategoryWheelContent(
    categories: List<TemplateCategory>,
    initialIndex: Int,
    viewportHeightPx: Int,
    onCategoryFocused: (Int) -> Unit,
    onCategoryClick: (String) -> Unit,
    config: StickerWheelConfig,
) {
    val categoryCount = categories.size
    val loopRepeatCount = 10_000
    val virtualCount = categoryCount * loopRepeatCount
    val middleBase = (loopRepeatCount / 2) * categoryCount
    val initialVirtualIndex = middleBase + initialIndex

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialVirtualIndex)
    val snapFling = rememberSnapFlingBehavior(lazyListState = listState, snapPosition = SnapPosition.Center)
    val coroutineScope = rememberCoroutineScope()

    val density = LocalDensity.current
    val slotPx = with(receiver = density) { config.slotHeight.toPx() }
    val verticalPadding = with(receiver = density) {
        ((viewportHeightPx.toDp() - config.slotHeight) / 2).coerceAtLeast(minimumValue = 0.dp)
    }

    LaunchedEffect(key1 = listState, key2 = slotPx, key3 = categoryCount) {
        snapshotFlow {
            val offsetIndex = if (slotPx > 0f) {
                (listState.firstVisibleItemScrollOffset / slotPx).roundToInt()
            } else {
                0
            }
            val virtualIndex = (listState.firstVisibleItemIndex + offsetIndex)
                .coerceIn(minimumValue = 0, maximumValue = virtualCount - 1)
            virtualIndex % categoryCount
        }
            .distinctUntilChanged()
            .collect { focusedIndex -> onCategoryFocused(focusedIndex) }
    }

    LazyColumn(
        state = listState,
        flingBehavior = snapFling,
        contentPadding = PaddingValues(vertical = verticalPadding),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(
            count = virtualCount,
            key = { virtualIndex -> virtualIndex },
        ) { virtualIndex ->
            val category = categories[virtualIndex % categoryCount]
            val interactionSource = remember { MutableInteractionSource() }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height = config.slotHeight),
                contentAlignment = Alignment.CenterEnd,
            ) {
                StickerWheelRow(
                    category = category,
                    config = config,
                    deltaProvider = {
                        listState.centerDelta(targetIndex = virtualIndex, slotPx = slotPx)
                    },
                    onClick = {
                        val delta = listState.centerDelta(targetIndex = virtualIndex, slotPx = slotPx)
                        if (abs(x = delta) < CenterClickThreshold) {
                            onCategoryClick(category.keyword)
                        } else {
                            coroutineScope.launch {
                                listState.animateScrollToItem(index = virtualIndex)
                            }
                        }
                    },
                    interactionSource = interactionSource,
                    modifier = Modifier
                        .padding(end = config.endPadding)
                        .graphicsLayer {
                            val delta = listState.centerDelta(targetIndex = virtualIndex, slotPx = slotPx)
                            translationY = -delta * slotPx
                            transformOrigin = TransformOrigin(
                                pivotFractionX = config.pivotFractionX,
                                pivotFractionY = 0.5f,
                            )
                            rotationZ = -delta * config.stepDegrees
                            // 7개(±3.5) 범위를 벗어난 항목만 숨기고, 화면 내 칩 밝기는 유지한다.
                            alpha = if (abs(x = delta) >= config.visibleSideCount) 0f else 1f
                        },
                )
            }
        }
    }
}

@Composable
private fun StickerWheelRow(
    category: TemplateCategory,
    config: StickerWheelConfig,
    deltaProvider: () -> Float,
    onClick: () -> Unit,
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier,
) {
    val distanceFromCenter: () -> Float = { abs(x = deltaProvider()) }
    val centerFraction: () -> Float = {
        (1f - distanceFromCenter()).coerceIn(minimumValue = 0f, maximumValue = 1f)
    }

    Row(
        modifier = modifier
            .size(width = config.layerWidth, height = config.rowHeight)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OverlappedStickerImages(
            imageResIds = category.stickers.map { sticker -> sticker.imageResId },
            config = config,
            distanceFromCenter = distanceFromCenter,
            centerFraction = centerFraction,
        )
        Spacer(
            modifier = Modifier.width(
                width = (config.labelGap - config.imageTrailingOverflowPadding).coerceAtLeast(
                    minimumValue = 0.dp,
                ),
            ),
        )
        StickerCategoryChip(
            label = category.keyword,
            labelAreaWidth = config.labelAreaWidth,
            centerFraction = centerFraction,
        )
    }
}

@Composable
private fun StickerCategoryChip(
    label: String,
    labelAreaWidth: Dp,
    centerFraction: () -> Float,
) {
    val chipBackgroundColor = ScoopColors.bgFill
    val textUnselectedColor = ScoopColors.textSecondary
    val textSelectedColor = ScoopColors.textOnBrand

    Box(
        modifier = Modifier.width(width = labelAreaWidth),
        contentAlignment = Alignment.CenterStart,
    ) {
        // 비선택 상태에서는 어두운 알약 칩을 그리고, 가운데에 가까워질수록 투명해져 뒤의 노란 바가 드러난다.
        Box(
            modifier = Modifier
                .drawBehind {
                    val unselectedAlpha = 1f - centerFraction()
                    if (unselectedAlpha > 0.01f) {
                        val radius = size.height / 2f
                        drawRoundRect(
                            color = chipBackgroundColor.copy(alpha = unselectedAlpha),
                            topLeft = Offset.Zero,
                            size = Size(width = size.width, height = size.height),
                            cornerRadius = CornerRadius(x = radius, y = radius),
                        )
                    }
                }
                .padding(
                    horizontal = ScoopSpacing.spacing16,
                    vertical = ScoopSpacing.spacing8,
                ),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = label,
                style = ScoopTypography.label1SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = {
                    lerp(
                        start = textUnselectedColor,
                        stop = textSelectedColor,
                        fraction = centerFraction(),
                    )
                },
            )
        }
    }
}

@Composable
private fun OverlappedStickerImages(
    imageResIds: List<Int>,
    config: StickerWheelConfig,
    distanceFromCenter: () -> Float,
    centerFraction: () -> Float,
) {
    val extraShiftPx = with(receiver = LocalDensity.current) {
        (config.centerImageShift - config.imageShift).toPx()
    }
    val visibleImages = imageResIds.take(n = 3)
    val lastImageIndex = (visibleImages.size - 1).coerceAtLeast(minimumValue = 0)

    Box(
        modifier = Modifier
            .size(
                width = config.imagesGroupWidth + config.imageOverflowPadding + config.imageTrailingOverflowPadding,
                height = config.rowHeight,
            )
            // 이미지 그룹에만 alpha + Offscreen을 적용해 칩은 밝기 변화를 받지 않고 겹침도 유지한다.
            .graphicsLayer {
                val decayFraction = (distanceFromCenter() / config.visibleSideCount).coerceIn(
                    minimumValue = 0f,
                    maximumValue = 1f,
                )
                alpha = floatLerp(
                    start = 1f,
                    stop = config.sideImageMinAlpha,
                    fraction = decayFraction,
                )
                compositingStrategy = CompositingStrategy.Offscreen
            }
            .padding(
                start = config.imageOverflowPadding,
                end = config.imageTrailingOverflowPadding,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier.size(width = config.imagesGroupWidth, height = config.baseImageSize),
        ) {
            visibleImages.forEachIndexed { imageIndex, imageResId ->
                val tilt = config.centerImageTilts.getOrElse(index = imageIndex) { 0f }
                Image(
                    painter = painterResource(id = imageResId),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .offset(x = config.imageShift * imageIndex)
                        .size(size = config.baseImageSize)
                        .graphicsLayer {
                            val clampedDistance = (distanceFromCenter() - config.flatCenterStepCount).coerceIn(
                                minimumValue = 0f,
                                maximumValue = config.maxStepForSizeDecay,
                            )
                            // 가운데 및 ±1칸은 50dp 유지, 이후 ±1칸마다 2dp씩 감소(50 → 50 → 48 → 46dp)
                            val targetSizeDp = config.centerImageSize.value - clampedDistance * config.stepImageSizeDelta.value
                            val scale = targetSizeDp / config.baseImageSize.value
                            val fraction = centerFraction()

                            scaleX = scale
                            scaleY = scale
                            // 가장 오른쪽 이미지(lastImageIndex)를 기준으로 왼쪽 이미지들이 더 넓게 펼쳐지도록 이동
                            translationX = -(lastImageIndex - imageIndex) * extraShiftPx * fraction
                            rotationZ = tilt * fraction
                        },
                )
            }
        }
    }
}

private fun LazyListState.centerDelta(
    targetIndex: Int,
    slotPx: Float,
): Float {
    if (slotPx <= 0f) return 0f
    return (targetIndex - firstVisibleItemIndex) - (firstVisibleItemScrollOffset / slotPx)
}
