package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopChipTabItem
import com.hachiware.scoop.core.designsystem.component.ScoopChipTabRow
import com.hachiware.scoop.core.designsystem.component.ScoopStickerCard
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.ui.transition.myStickerSharedKey
import com.hachiware.scoop.core.ui.transition.navSharedBounds
import com.hachiware.scoop.domain.sticker.model.MySticker
import com.hachiware.scoop.domain.sticker.model.SavedSticker
import com.hachiware.scoop.feature.edit.impl.contract.StickerCategory
import com.hachiware.scoop.feature.edit.impl.sticker.fileStickerKey
import com.hachiware.scoop.feature.edit.impl.sticker.rememberStickerOutline
import com.hachiware.scoop.feature.edit.impl.sticker.stickerDrawableRes
import com.hachiware.scoop.feature.edit.impl.sticker.stickerKeys
import com.hachiware.scoop.feature.edit.impl.sticker.urlStickerKey
import java.io.File
import com.hachiware.scoop.core.resource.R as ResourceR

private const val StickerPanelHeightFraction = 0.5f
private val StickerPanelMinHeight = 300.dp
private val StickerGridSpacing = 10.dp
private const val StickerMinColumnCount = 3
private const val StickerMaxColumnCount = 4
private val StickerCellMinSize = 100.dp
private val StickerCellMaxSize = 120.dp
private const val AddStickerItemKey = "add"

// 카드 한 변에 대한 스티커의 불투명한 부분의 긴 변 비율이다.
private const val StickerFillFraction = 0.75f
private val AddIconSize = 32.dp

private val StickerTabs: List<ScoopChipTabItem> = StickerCategory.entries.map { category ->
    if (category == StickerCategory.Saved) {
        ScoopChipTabItem.Icon(
            iconRes = ResourceR.drawable.ic_bookmark,
            contentDescription = category.label,
        )
    } else {
        ScoopChipTabItem.Label(text = category.label)
    }
}

@Composable
internal fun EditStickerPanel(
    selectedCategory: StickerCategory,
    onCategoryClick: (StickerCategory) -> Unit,
    onStickerClick: (stickerKey: String) -> Unit,
    modifier: Modifier = Modifier,
    myStickers: List<MySticker> = emptyList(),
    savedStickers: List<SavedSticker> = emptyList(),
    onAddStickerClick: () -> Unit = {},
) {
    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val gridState = key(selectedCategory) { rememberLazyGridState() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = StickerPanelMinHeight)
            .fillMaxHeight(fraction = StickerPanelHeightFraction)
            .padding(top = ScoopSpacing.spacing24),
    ) {
        ScoopChipTabRow(
            items = StickerTabs,
            selectedIndex = selectedCategory.ordinal,
            onTabClick = { index -> onCategoryClick(StickerCategory.entries[index]) },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = ScoopLayout.screenPadding),
        )
        Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing20))
        LazyVerticalGrid(
            columns = StickerGridCells,
            modifier = Modifier
                .fillMaxWidth()
                .weight(weight = 1f),
            state = gridState,
            contentPadding = PaddingValues(
                start = ScoopLayout.screenPadding,
                end = ScoopLayout.screenPadding,
                bottom = maxOf(a = navigationBarInset, b = ScoopSpacing.spacing40),
            ),
            verticalArrangement = Arrangement.spacedBy(space = StickerGridSpacing),
            horizontalArrangement = Arrangement.spacedBy(
                space = StickerGridSpacing,
                alignment = Alignment.CenterHorizontally,
            ),
        ) {
            if (selectedCategory == StickerCategory.Saved) {
                items(count = savedStickers.size, key = { index -> savedStickers[index].id }) { index ->
                    val sticker = savedStickers[index]
                    SavedStickerCard(
                        sticker = sticker,
                        onClick = { onStickerClick(urlStickerKey(url = sticker.imageUrl)) },
                        modifier = Modifier.aspectRatio(ratio = 1f),
                    )
                }
            }
            if (selectedCategory == StickerCategory.MyStickers) {
                item(key = AddStickerItemKey) {
                    AddStickerCard(
                        onClick = onAddStickerClick,
                        modifier = Modifier.aspectRatio(ratio = 1f),
                    )
                }
                items(count = myStickers.size, key = { index -> myStickers[index].id }) { index ->
                    val sticker = myStickers[index]
                    MyStickerCard(
                        sticker = sticker,
                        contentDescription = "${selectedCategory.label} ${index + 1}",
                        onClick = { onStickerClick(fileStickerKey(path = sticker.imagePath)) },
                        modifier = Modifier.aspectRatio(ratio = 1f),
                    )
                }
            }
            val stickerKeys = selectedCategory.stickerKeys
            items(count = stickerKeys.size, key = { index -> stickerKeys[index] }) { index ->
                val stickerKey = stickerKeys[index]
                ResourceStickerCard(
                    stickerKey = stickerKey,
                    contentDescription = "${selectedCategory.label} 스티커 ${index + 1}",
                    onClick = { onStickerClick(stickerKey) },
                    modifier = Modifier.aspectRatio(ratio = 1f),
                )
            }
        }
    }
}

/**
 * 셀이 [StickerCellMinSize] 이상이면 열을 [StickerMaxColumnCount]까지 늘린다.
 * 셀은 [StickerCellMaxSize]보다 커지지 않고, 남는 너비는 그리드 양옆에 둔다.
 */
private object StickerGridCells : GridCells {
    override fun Density.calculateCrossAxisCellSizes(availableSize: Int, spacing: Int): List<Int> {
        val count = ((availableSize + spacing) / (StickerCellMinSize.roundToPx() + spacing))
            .coerceIn(minimumValue = StickerMinColumnCount, maximumValue = StickerMaxColumnCount)
        val cellSize = minOf(
            a = (availableSize - spacing * (count - 1)) / count,
            b = StickerCellMaxSize.roundToPx(),
        )
        return List(size = count) { cellSize }
    }
}

/** 투명한 여백을 빼고 [StickerFillFraction]만큼 채운다. */
@Composable
private fun ResourceStickerCard(
    stickerKey: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val outline by rememberStickerOutline(stickerKey = stickerKey)

    ScoopStickerCard(onClick = onClick, modifier = modifier) {
        Image(
            painter = painterResource(id = stickerDrawableRes(stickerKey = stickerKey)),
            contentDescription = contentDescription,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val bounds = outline.bounds(rotationDegrees = 0f)
                    val scale = StickerFillFraction / maxOf(a = bounds.width, b = bounds.height)
                    scaleX = scale
                    scaleY = scale
                    translationX = -bounds.center.x * size.width * scale
                    translationY = -bounds.center.y * size.height * scale
                },
        )
    }
}

@Composable
private fun AddStickerCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScoopStickerCard(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(id = ResourceR.drawable.ic_plus),
            contentDescription = "내 스티커 추가",
            modifier = Modifier.size(size = AddIconSize),
            tint = ScoopColors.textTertiary,
        )
    }
}

@Composable
private fun SavedStickerCard(
    sticker: SavedSticker,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScoopStickerCard(onClick = onClick, modifier = modifier) {
        AsyncImage(
            model = sticker.imageUrl,
            contentDescription = sticker.name,
            modifier = Modifier.fillMaxSize(fraction = StickerFillFraction),
        )
    }
}

/** 방금 저장한 스티커는 가져오기 화면의 객체가 이 자리로 옮겨 온다. */
@Composable
private fun MyStickerCard(
    sticker: MySticker,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScoopStickerCard(onClick = onClick, modifier = modifier) {
        Box(
            modifier = Modifier.fillMaxSize(fraction = StickerFillFraction),
            contentAlignment = Alignment.Center,
        ) {
            // 전환이 객체의 모양 그대로 끝나도록 영역을 이미지 비율에 맞춘다.
            AsyncImage(
                model = File(sticker.imagePath),
                contentDescription = contentDescription,
                modifier = Modifier
                    .aspectRatio(ratio = sticker.width.toFloat() / sticker.height)
                    .navSharedBounds(key = myStickerSharedKey(stickerId = sticker.id)),
            )
        }
    }
}

@Preview(
    name = "EditStickerPanel",
    showBackground = true,
    backgroundColor = 0xFF090A0C,
    widthDp = 360
)
@Composable
private fun EditStickerPanelPreview() {
    EditStickerPanel(
        selectedCategory = StickerCategory.YearEnd,
        onCategoryClick = {},
        onStickerClick = {},
    )
}
