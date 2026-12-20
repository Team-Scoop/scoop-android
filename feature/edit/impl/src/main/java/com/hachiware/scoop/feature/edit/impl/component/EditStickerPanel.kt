package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopChipTabRow
import com.hachiware.scoop.core.designsystem.component.ScoopStickerCard
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.ui.transition.myStickerSharedKey
import com.hachiware.scoop.core.ui.transition.navSharedBounds
import com.hachiware.scoop.domain.sticker.model.MySticker
import com.hachiware.scoop.feature.edit.impl.contract.StickerCategory
import java.io.File
import com.hachiware.scoop.core.resource.R as ResourceR

private val StickerPanelHeight = 308.dp
private val StickerGridSpacing = 10.dp
private const val StickerColumnCount = 3
private const val AddStickerItemKey = "add"
private val MyStickerImageSize = 60.dp
private val AddIconSize = 32.dp

@Composable
internal fun EditStickerPanel(
    selectedCategory: StickerCategory,
    onCategoryClick: (StickerCategory) -> Unit,
    onStickerClick: (stickerKey: String) -> Unit,
    modifier: Modifier = Modifier,
    myStickers: List<MySticker> = emptyList(),
    onAddStickerClick: () -> Unit = {},
) {
    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val gridState = key(selectedCategory) { rememberLazyGridState() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(height = StickerPanelHeight)
            .padding(top = ScoopSpacing.spacing24),
    ) {
        ScoopChipTabRow(
            labels = StickerCategory.entries.map { category -> category.label },
            selectedIndex = selectedCategory.ordinal,
            onTabClick = { index -> onCategoryClick(StickerCategory.entries[index]) },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = ScoopLayout.screenPadding),
        )
        Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing20))
        LazyVerticalGrid(
            columns = GridCells.Fixed(count = StickerColumnCount),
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
            horizontalArrangement = Arrangement.spacedBy(space = StickerGridSpacing),
        ) {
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
            items(count = stickerKeys.size) { index ->
                val stickerKey = stickerKeys[index]
                ScoopStickerCard(
                    stickerRes = stickerDrawableRes(stickerKey = stickerKey),
                    contentDescription = "${selectedCategory.label} 스티커 ${index + 1}",
                    onClick = { onStickerClick(stickerKey) },
                    modifier = Modifier.aspectRatio(ratio = 1f),
                )
            }
        }
    }
}

/** 사진에서 스티커를 새로 가져오는 칸. */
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

/** 저장한 스티커 한 칸. 방금 저장한 스티커는 가져오기 화면의 객체가 이 자리로 옮겨 온다. */
@Composable
private fun MyStickerCard(
    sticker: MySticker,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScoopStickerCard(onClick = onClick, modifier = modifier) {
        Box(
            modifier = Modifier.size(size = MyStickerImageSize),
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
