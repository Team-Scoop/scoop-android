package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.offset
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.size.ScoopSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.domain.archive.model.ArchiveSortOrder
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveList
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveStickerFilter
import com.hachiware.scoop.feature.archive.impl.contract.label
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import com.hachiware.scoop.core.resource.R as ResourceR

private const val ChipColorTransitionMillis = 150
private const val ChipFadeMillis = 150

/** 고른 칩이 움직이기까지의 대기 시간. 앞의 칩이 사라지는 모습을 바로 덮지 않게 한다. */
private const val ChipSlideDelayMillis = 50
private const val ChipSlideMillis = 300

/** 빠르게 출발해 앞자리에 가까워질수록 길게 감속한다. */
internal val ArchiveSlideEasing = CubicBezierEasing(a = 0.2f, b = 0f, c = 0f, d = 1f)

/** 사라진 칩이 다시 나타나기까지의 대기 시간. 고른 칩의 이동이 끝나기 조금 전에 나타나게 한다. */
private const val ChipReappearDelayMillis = 70
private const val ChipHiddenScale = 0.9f

private val ChipVerticalPadding = ScoopSpacing.spacing8

/** 머리줄에서 가장 높은 필터 칩의 높이. 글자 크기 설정을 따라 커진다. */
private val headerHeight: Dp
    @Composable
    get() = with(receiver = LocalDensity.current) {
        (ScoopTypography.label1Medium.lineHeight.toDp() + ChipVerticalPadding * 2)
            .coerceAtLeast(minimumValue = ScoopSize.buttonSm)
    }

/**
 * 탭 아래의 목록 머리줄. 왼쪽 [leading]은 탭과 모드에 따라 바뀌고, 오른쪽 정렬 버튼은 두 탭이 함께 쓴다.
 *
 * [leading]이 바뀔 때 아래 목록이 움직이지 않도록 높이를 고정한다.
 */
@Composable
internal fun ArchiveListHeader(
    sortLabel: String,
    onSortClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height = headerHeight)
            .padding(horizontal = ScoopLayout.screenPadding),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 큰 글꼴에서도 정렬 버튼이 밀려나지 않도록 왼쪽에는 버튼을 놓고 남은 너비만 준다.
        Box(
            modifier = Modifier.weight(weight = 1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            leading()
        }
        SortButton(text = sortLabel, onClick = onSortClick)
    }
}

/**
 * 스티커 탭의 필터 칩. 고른 칩이 항상 맨 앞에 놓인다.
 *
 * 뒤의 칩을 고르면 그 칩이 앞자리로 미끄러지고, 앞에 있던 칩은 제자리에서 사라졌다가 뒷자리에서 다시 나타난다.
 * 큰 글꼴에서 두 칩이 너비를 넘치면 옆으로 스크롤한다.
 */
@Composable
internal fun ArchiveStickerFilterChips(
    selectedFilter: ArchiveStickerFilter,
    onFilterClick: (ArchiveStickerFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val motions = remember {
        ArchiveStickerFilter.entries.map { filter -> FilterChipMotion(isFront = filter == selectedFilter) }
    }

    val scrollState = rememberScrollState()

    LaunchedEffect(key1 = selectedFilter) {
        // 스크롤한 채로 뒤의 칩을 골라도 앞자리로 온 칩이 보이게 한다.
        launch {
            scrollState.animateScrollTo(
                value = 0,
                animationSpec = tween(
                    durationMillis = ChipSlideMillis,
                    delayMillis = ChipSlideDelayMillis,
                    easing = ArchiveSlideEasing,
                ),
            )
        }
        motions.forEachIndexed { index, motion ->
            launch {
                if (index == selectedFilter.ordinal) motion.moveToFront() else motion.reappearAtBack()
            }
        }
    }

    Layout(
        content = {
            ArchiveStickerFilter.entries.forEachIndexed { index, filter ->
                FilterChip(
                    text = filter.label,
                    selected = filter == selectedFilter,
                    highlighted = motions[index].highlighted,
                    onClick = { onFilterClick(filter) },
                )
            }
        },
        modifier = modifier
            .horizontalScroll(state = scrollState)
            .selectableGroup(),
    ) { measurables, constraints ->
        val gap = ScoopSpacing.spacing8.roundToPx()
        var usedWidth = 0
        val placeables = measurables.map { measurable ->
            measurable.measure(
                constraints = constraints.copy(minWidth = 0, minHeight = 0)
                    .offset(horizontal = -usedWidth),
            ).also { placeable -> usedWidth += placeable.width + gap }
        }
        val contentWidth = usedWidth - gap

        layout(
            width = constraints.constrainWidth(width = contentWidth),
            height = constraints.constrainHeight(height = placeables.maxOf { placeable -> placeable.height }),
        ) {
            placeables.forEachIndexed { index, placeable ->
                val motion = motions[index]
                val backX = contentWidth - placeable.width
                placeable.placeRelativeWithLayer(
                    x = (backX * motion.backFraction.value).roundToInt(),
                    y = 0,
                    // 자리를 바꾸며 겹치는 동안 고른 칩이 위에 보이고 먼저 눌리게 한다.
                    zIndex = if (index == selectedFilter.ordinal) 1f else 0f,
                ) {
                    val visibility = motion.visibility.value
                    val scale = ChipHiddenScale + (1f - ChipHiddenScale) * visibility
                    alpha = visibility
                    scaleX = scale
                    scaleY = scale
                }
            }
        }
    }
}

/** 필터 칩 하나의 자리와 보이는 정도. 도중에 다른 칩을 골라도 지금 모습에서 이어서 움직인다. */
private class FilterChipMotion(isFront: Boolean) {
    /** 0이면 앞자리, 1이면 뒷자리. */
    val backFraction = Animatable(initialValue = if (isFront) 0f else 1f)
    val visibility = Animatable(initialValue = 1f)

    /** 고른 칩의 색으로 그릴지. 사라지는 칩은 다 사라질 때까지 고른 색을 유지한다. */
    var highlighted by mutableStateOf(value = isFront)
        private set

    suspend fun moveToFront() = coroutineScope {
        highlighted = true
        launch {
            visibility.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = ChipFadeMillis, easing = LinearEasing),
            )
        }
        launch {
            backFraction.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = ChipSlideMillis,
                    delayMillis = ChipSlideDelayMillis,
                    easing = ArchiveSlideEasing,
                ),
            )
        }
    }

    suspend fun reappearAtBack() {
        // 이미 뒷자리에 있으면 사라질 필요가 없다. 화면에 처음 놓일 때도 여기에 해당한다.
        if (backFraction.value < 1f) {
            visibility.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = ChipFadeMillis, easing = LinearEasing),
            )
            backFraction.snapTo(targetValue = 1f)
        }
        highlighted = false
        visibility.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = ChipFadeMillis,
                delayMillis = ChipReappearDelayMillis,
                easing = LinearEasing,
            ),
        )
    }
}

/** 템플릿 탭의 보관 개수. */
@Composable
internal fun ArchiveTemplateCount(
    templateCount: Int,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "보관한 템플릿 $templateCount",
        modifier = modifier,
        color = ScoopColors.textTertiary,
        style = ScoopTypography.label2Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** 선택 모드의 전체 선택·해제 버튼과 선택 개수. */
@Composable
internal fun ArchiveSelectAllToggle(
    selectedCount: Int,
    isAllSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .heightIn(min = ScoopSize.buttonSm)
            .clickable(
                interactionSource = null,
                indication = null,
                onClickLabel = if (isAllSelected) "전체 선택 해제" else "전체 선택",
                role = Role.Checkbox,
                onClick = onClick,
            ),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing6),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ArchiveSelectionIndicator(selected = isAllSelected)
        Text(
            text = "${selectedCount}개",
            color = ScoopColors.textTertiary,
            style = ScoopTypography.label2Medium,
        )
    }
}

/** 나만의 스티커는 보관한 것이 아니라 만든 것이므로 최신순의 이름이 다르다. */
internal fun sortLabel(
    list: ArchiveList,
    sortOrder: ArchiveSortOrder,
): String = if (list == ArchiveList.MySticker && sortOrder == ArchiveSortOrder.Recent) {
    "최근 만든 순"
} else {
    sortOrder.label
}

@Composable
private fun FilterChip(
    text: String,
    selected: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit,
) {
    // 고른 색은 칩이 사라진 뒤에 빠지므로, 다시 나타날 때 남아 보이지 않게 바로 바꾼다.
    val colorSpec: AnimationSpec<Color> = if (highlighted) {
        tween(durationMillis = ChipColorTransitionMillis)
    } else {
        snap()
    }
    // 색이 바뀌는 동안 다시 구성하지 않도록 두 값은 그리기 단계에서만 읽는다.
    val containerColor = animateColorAsState(
        targetValue = if (highlighted) ScoopColors.brandDefault else ScoopColors.bgFill,
        animationSpec = colorSpec,
        label = "ArchiveFilterChipContainerColor",
    )
    val textColor = animateColorAsState(
        targetValue = if (highlighted) ScoopColors.textOnBrand else ScoopColors.textTertiary,
        animationSpec = colorSpec,
        label = "ArchiveFilterChipTextColor",
    )

    // Material의 Text는 색을 값으로만 받아, 그릴 때 색을 읽는 BasicText에 같은 기본 스타일을 합쳐 쓴다.
    BasicText(
        text = text,
        modifier = Modifier
            .clip(shape = ScoopShapes.chip)
            .drawBehind { drawRect(color = containerColor.value) }
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = ScoopSpacing.spacing10, vertical = ChipVerticalPadding),
        style = LocalTextStyle.current.merge(
            other = if (highlighted) ScoopTypography.label1SemiBold else ScoopTypography.label1Medium,
        ),
        color = { textColor.value },
    )
}

@Composable
private fun SortButton(
    text: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .heightIn(min = ScoopSize.buttonSm)
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = ScoopColors.textTertiary,
            style = ScoopTypography.label2Medium,
            maxLines = 1,
        )
        Icon(
            painter = painterResource(id = ResourceR.drawable.ic_chevron_right),
            contentDescription = null,
            modifier = Modifier
                .size(size = ScoopIconSize.size16)
                .graphicsLayer { rotationZ = 90f },
            tint = ScoopColors.textTertiary,
        )
    }
}

@Preview(name = "ArchiveListHeader", showBackground = true, backgroundColor = 0xFF090A0C)
@Preview(
    name = "ArchiveListHeader · 큰 글꼴",
    showBackground = true,
    backgroundColor = 0xFF090A0C,
    widthDp = 320,
    fontScale = 2f,
)
@Composable
private fun ArchiveListHeaderPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing16)) {
        ArchiveListHeader(sortLabel = ArchiveSortOrder.Recent.label, onSortClick = {}) {
            ArchiveStickerFilterChips(
                selectedFilter = ArchiveStickerFilter.Saved,
                onFilterClick = {})
        }
        ArchiveListHeader(sortLabel = ArchiveSortOrder.Recent.label, onSortClick = {}) {
            ArchiveTemplateCount(templateCount = 6)
        }
        ArchiveListHeader(sortLabel = ArchiveSortOrder.Recent.label, onSortClick = {}) {
            ArchiveSelectAllToggle(selectedCount = 2, isAllSelected = false, onClick = {})
        }
    }
}
