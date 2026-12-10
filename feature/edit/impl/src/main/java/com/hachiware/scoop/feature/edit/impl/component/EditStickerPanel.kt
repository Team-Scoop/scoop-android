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
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.feature.edit.impl.R
import com.hachiware.scoop.feature.edit.impl.contract.StickerCategory

/** 스티커 영역 전체 높이다. 내비게이션 바 뒤쪽까지 포함한다. */
private val StickerPanelHeight = 308.dp
private val StickerGridSpacing = 10.dp
private const val StickerColumnCount = 3

/** 분류마다 보여주는 샘플 스티커 수다. */
private val StickerCategory.sampleStickerCount: Int
    get() = when (this) {
        StickerCategory.Minimal -> 7
        StickerCategory.Trend -> 8
        StickerCategory.Travel -> 12
        StickerCategory.Mood -> 5
        StickerCategory.Humor -> 10
    }

/**
 * 분류 탭과 스티커 격자를 세로로 둔 스티커 영역이다. 높이는 고정하고 격자만 세로로 스크롤한다.
 * 카드는 3열의 너비에 맞춘 정사각형이다. 분류를 바꾸면 격자는 맨 위부터 보여준다.
 * 격자 끝에는 최소 40dp 여백을 두며, 내비게이션 바 인셋이 더 크면 인셋을 따른다.
 */
@Composable
internal fun EditStickerPanel(
    selectedCategory: StickerCategory,
    onCategoryClick: (StickerCategory) -> Unit,
    onStickerClick: () -> Unit,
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
        EditChipTabRow(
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
                bottom = maxOf(navigationBarInset, ScoopSpacing.spacing40),
            ),
            verticalArrangement = Arrangement.spacedBy(space = StickerGridSpacing),
            horizontalArrangement = Arrangement.spacedBy(space = StickerGridSpacing),
        ) {
            // TODO(resource-owner): 분류별 실제 스티커 에셋이 필요하다. 지금은 sample_sticker_sparkle을 반복해 사용한다.
            items(count = selectedCategory.sampleStickerCount) { index ->
                StickerCard(
                    stickerRes = R.drawable.sample_sticker_sparkle,
                    contentDescription = "${selectedCategory.label} 스티커 ${index + 1}",
                    onClick = onStickerClick,
                    modifier = Modifier.aspectRatio(ratio = 1f),
                )
            }
        }
    }
}

@Preview(name = "EditStickerPanel", showBackground = true, backgroundColor = 0xFF111111, widthDp = 360)
@Composable
private fun EditStickerPanelPreview() {
    EditStickerPanel(
        selectedCategory = StickerCategory.Minimal,
        onCategoryClick = {},
        onStickerClick = {},
    )
}
