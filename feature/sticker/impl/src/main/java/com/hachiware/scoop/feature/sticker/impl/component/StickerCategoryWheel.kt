package com.hachiware.scoop.feature.sticker.impl.component

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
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
    val cardSize: Dp = 36.dp,
    val centerCardSize: Dp = 52.dp,
    val cardShift: Dp = 22.dp,
    val centerCardShift: Dp = 44.dp,
    val cardCornerRadius: Dp = 8.dp,
    val centerCardTilts: FloatArray = floatArrayOf(-8f, 4f, -6f),
    val labelGap: Dp = 24.dp,
    val labelAreaWidth: Dp = 128.dp,
    val highlightHeight: Dp = 42.dp,
    // 가운데에서 왼쪽으로 넓게 펼쳐지고 회전한 카드가 Offscreen 버퍼에서 잘리지 않도록 여유 영역 확보
    val cardOverflowPadding: Dp = 72.dp,
    val rowHeight: Dp = 84.dp,
    val pivotRadius: Dp = 180.dp,
    val endPadding: Dp = 0.dp,
) {
    val centerCardScale: Float = centerCardSize.value / cardSize.value
    val cardsGroupWidth: Dp = cardSize + cardShift * 2
    val itemWidth: Dp = cardsGroupWidth + labelGap + labelAreaWidth
    val layerWidth: Dp = itemWidth + cardOverflowPadding
    val slotHeight: Dp = (pivotRadius + labelAreaWidth / 2) * (stepDegrees * PI.toFloat() / 180f)
    val pivotFractionX: Float = (layerWidth + pivotRadius).value / layerWidth.value
}

private val DefaultStickerWheelConfig = StickerWheelConfig()

/**
 * 우측 회전 중심을 기준으로 호를 그리며 스크롤되는 시계형 스티커 카테고리 휠.
 *
 * 스크롤 오프셋 읽기를 [graphicsLayer], [drawBehind], [BasicText]의 `color` 람다 등
 * draw 단계에만 국한해 스크롤 중 불필요한 recomposition 없이 동작한다.
 */
@Composable
internal fun StickerCategoryWheel(
    categories: List<String>,
    initialIndex: Int,
    onCategoryFocused: (Int) -> Unit,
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
                config = config,
            )
        }
    }
}

@Composable
private fun StickerCategoryWheelContent(
    categories: List<String>,
    initialIndex: Int,
    viewportHeightPx: Int,
    onCategoryFocused: (Int) -> Unit,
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
    val context = LocalContext.current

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
            val label = categories[virtualIndex % categoryCount]
            val interactionSource = remember { MutableInteractionSource() }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height = config.slotHeight),
                contentAlignment = Alignment.CenterEnd,
            ) {
                StickerWheelRow(
                    label = label,
                    config = config,
                    centerFraction = {
                        val delta = listState.centerDelta(targetIndex = virtualIndex, slotPx = slotPx)
                        (1f - abs(x = delta)).coerceIn(minimumValue = 0f, maximumValue = 1f)
                    },
                    onClick = {
                        // TODO: 클릭 이벤트 확인용 임시 토스트. 추후 상세 이동 등으로 교체한다.
                        Toast.makeText(context, label, Toast.LENGTH_SHORT).show()
                        coroutineScope.launch {
                            listState.animateScrollToItem(index = virtualIndex)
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
                            alpha = (1f - abs(x = delta) / config.visibleSideCount).coerceIn(
                                minimumValue = 0f,
                                maximumValue = 1f,
                            )
                            // Offscreen 합성을 사용해야 alpha < 1f 구간에서도 겹친 카드가 비치지 않고 z축 위 카드만 온전하게 보인다.
                            compositingStrategy = CompositingStrategy.Offscreen
                        },
                )
            }
        }
    }
}

@Composable
private fun StickerWheelRow(
    label: String,
    config: StickerWheelConfig,
    centerFraction: () -> Float,
    onClick: () -> Unit,
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .size(width = config.layerWidth, height = config.rowHeight)
            .padding(start = config.cardOverflowPadding)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OverlappedStickerCards(
            config = config,
            centerFraction = centerFraction,
        )
        Spacer(modifier = Modifier.width(width = config.labelGap))
        StickerCategoryChip(
            label = label,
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
                    vertical = ScoopSpacing.spacing4,
                ),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = label,
                style = ScoopTypography.body2Medium,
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
private fun OverlappedStickerCards(
    config: StickerWheelConfig,
    centerFraction: () -> Float,
) {
    val cardShape = remember(key1 = config.cardCornerRadius) {
        RoundedCornerShape(size = config.cardCornerRadius)
    }
    val cardFillColor = ScoopColors.textSecondary
    val cardBorderColor = ScoopColors.textPrimary
    val extraShiftPx = with(receiver = LocalDensity.current) {
        (config.centerCardShift - config.cardShift).toPx()
    }

    Box(
        modifier = Modifier.size(width = config.cardsGroupWidth, height = config.cardSize),
    ) {
        repeat(times = 3) { cardIndex ->
            val tilt = config.centerCardTilts.getOrElse(index = cardIndex) { 0f }
            Box(
                modifier = Modifier
                    .offset(x = config.cardShift * cardIndex)
                    .size(size = config.cardSize)
                    .graphicsLayer {
                        val fraction = centerFraction()
                        val scale = 1f + (config.centerCardScale - 1f) * fraction
                        scaleX = scale
                        scaleY = scale
                        // 가장 오른쪽 카드(index = 2)를 기준으로 왼쪽 카드들이 더 넓게 펼쳐지도록 이동
                        translationX = -(2 - cardIndex) * extraShiftPx * fraction
                        rotationZ = tilt * fraction
                    }
                    .background(color = cardFillColor, shape = cardShape)
                    .border(width = 1.5.dp, color = cardBorderColor, shape = cardShape),
            )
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
