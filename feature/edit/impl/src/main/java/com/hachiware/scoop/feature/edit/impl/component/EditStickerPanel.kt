package com.hachiware.scoop.feature.edit.impl.component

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
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.hachiware.scoop.domain.sticker.model.StickerCategory
import com.hachiware.scoop.domain.sticker.model.StickerItem
import com.hachiware.scoop.feature.edit.impl.contract.RemoteStickerRequest
import com.hachiware.scoop.feature.edit.impl.contract.StickerTab
import com.hachiware.scoop.feature.edit.impl.sticker.fileStickerKey
import com.hachiware.scoop.feature.edit.impl.sticker.urlStickerKey
import java.io.File
import com.hachiware.scoop.core.resource.R as ResourceR

internal const val EditPanelHeightFraction = 0.5f
internal val EditPanelMinHeight = 300.dp
private val StickerGridSpacing = 10.dp
private const val StickerMinColumnCount = 3
private const val StickerMaxColumnCount = 4
private val StickerCellMinSize = 100.dp
private val StickerCellMaxSize = 120.dp
private const val AddStickerItemKey = "add"
private const val MyStickersLabel = "내 스티커"

// 카드 한 변에 대한 스티커의 불투명한 부분의 긴 변 비율이다.
private const val StickerFillFraction = 0.75f
private val AddIconSize = 32.dp

/** 좁은 칩에 넣는 짧은 이름. */
// TODO: 스티커 분류와 이름이 확정되면 맞춘다.
private val StickerCategory.tabLabel: String
    get() = when (this) {
        StickerCategory.TRENDING -> "트렌드"
        StickerCategory.YEAR_END -> "연말"
        StickerCategory.ACTIVITY -> "일상"
        StickerCategory.MOMENT -> "순간"
        StickerCategory.FOOD_AND_PLAY -> "먹고 놀고"
        StickerCategory.AESTHETIC -> "감성"
        StickerCategory.TEXT -> "텍스트"
        StickerCategory.POINT -> "포인트"
        StickerCategory.ME -> MyStickersLabel
    }

private val StickerTabItems: List<ScoopChipTabItem> = StickerTab.entries.map { tab ->
    when (tab) {
        StickerTab.Saved -> ScoopChipTabItem.Icon(
            iconRes = ResourceR.drawable.ic_bookmark,
            contentDescription = "보관한 스티커",
        )

        StickerTab.MyStickers -> ScoopChipTabItem.Label(text = MyStickersLabel)
        is StickerTab.Catalog -> ScoopChipTabItem.Label(text = tab.category.tabLabel)
    }
}

@Composable
internal fun EditStickerPanel(
    selectedTab: StickerTab,
    onTabClick: (StickerTab) -> Unit,
    onMyStickerClick: (stickerKey: String) -> Unit,
    onRemoteStickerClick: (request: RemoteStickerRequest) -> Unit,
    modifier: Modifier = Modifier,
    myStickers: List<MySticker> = emptyList(),
    savedStickers: List<SavedSticker> = emptyList(),
    catalogStickers: List<StickerItem> = emptyList(),
    onAddStickerClick: () -> Unit = {},
) {
    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val gridState = key(selectedTab) { rememberLazyGridState() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = EditPanelMinHeight)
            .fillMaxHeight(fraction = EditPanelHeightFraction)
            .padding(top = ScoopSpacing.spacing24),
    ) {
        ScoopChipTabRow(
            items = StickerTabItems,
            selectedIndex = StickerTab.entries.indexOf(element = selectedTab),
            onTabClick = { index -> onTabClick(StickerTab.entries[index]) },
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
            when (selectedTab) {
                StickerTab.Saved -> items(items = savedStickers, key = { sticker -> sticker.id }) { sticker ->
                    CatalogStickerCard(
                        name = sticker.name,
                        imageUrl = sticker.imageUrl,
                        onClick = {
                            onRemoteStickerClick(
                                RemoteStickerRequest(
                                    stickerKey = urlStickerKey(url = sticker.imageUrl),
                                    stickerId = sticker.id,
                                ),
                            )
                        },
                        modifier = Modifier.aspectRatio(ratio = 1f),
                    )
                }

                StickerTab.MyStickers -> {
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
                            contentDescription = "$MyStickersLabel ${index + 1}",
                            onClick = { onMyStickerClick(fileStickerKey(path = sticker.imagePath)) },
                            modifier = Modifier.aspectRatio(ratio = 1f),
                        )
                    }
                }

                is StickerTab.Catalog -> items(
                    items = catalogStickers.filter { sticker -> sticker.firstStickerMood == selectedTab.category },
                    key = { sticker -> sticker.id },
                ) { sticker ->
                    CatalogStickerCard(
                        name = sticker.name,
                        imageUrl = sticker.stickerUrl,
                        onClick = {
                            onRemoteStickerClick(
                                RemoteStickerRequest(
                                    stickerKey = urlStickerKey(url = sticker.stickerUrl),
                                    stickerId = sticker.id,
                                ),
                            )
                        },
                        modifier = Modifier.aspectRatio(ratio = 1f),
                    )
                }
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
private fun CatalogStickerCard(
    name: String,
    imageUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScoopStickerCard(onClick = onClick, modifier = modifier) {
        AsyncImage(
            model = imageUrl,
            contentDescription = name,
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
        selectedTab = StickerTab.Catalog(category = StickerCategory.YEAR_END),
        onTabClick = {},
        onMyStickerClick = {},
        onRemoteStickerClick = {},
    )
}
