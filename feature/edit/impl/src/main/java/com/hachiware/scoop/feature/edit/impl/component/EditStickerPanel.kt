package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.component.ScoopChipTabRow
import com.hachiware.scoop.core.designsystem.component.ScoopStickerCard
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.feature.edit.impl.contract.StickerCategory

private val StickerPanelHeight = 308.dp
private val StickerGridSpacing = 10.dp
private const val StickerColumnCount = 3

@Composable
internal fun EditStickerPanel(
    selectedCategory: StickerCategory,
    onCategoryClick: (StickerCategory) -> Unit,
    onStickerClick: (stickerKey: String) -> Unit,
    modifier: Modifier = Modifier,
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

@Preview(
    name = "EditStickerPanel",
    showBackground = true,
    backgroundColor = 0xFF111111,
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
