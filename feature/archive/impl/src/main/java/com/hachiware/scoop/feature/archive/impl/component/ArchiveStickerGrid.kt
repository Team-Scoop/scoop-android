package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import coil3.compose.AsyncImage
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing

private const val StickerColumnCount = 3

/**
 * 그리드에 놓는 스티커 한 칸.
 *
 * @property imageModel Coil에 넘기는 이미지. 보관한 스티커는 URL, 나만의 스티커는 파일이다.
 */
internal data class ArchiveStickerItem(
    val key: String,
    val imageModel: Any,
    val contentDescription: String,
)

/** 스티커 탭의 3열 목록. */
@Composable
internal fun ArchiveStickerGrid(
    stickers: List<ArchiveStickerItem>,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(count = StickerColumnCount),
        modifier = modifier.fillMaxSize(),
        state = state,
        contentPadding = PaddingValues(
            start = ScoopLayout.screenPadding,
            top = ScoopSpacing.spacing24,
            end = ScoopLayout.screenPadding,
            bottom = ScoopBottomBarDefaults.ReservedBottomSpace + ScoopSpacing.spacing16,
        ),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing10),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing16),
    ) {
        items(items = stickers, key = { sticker -> sticker.key }) { sticker ->
            AsyncImage(
                model = sticker.imageModel,
                contentDescription = sticker.contentDescription,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(ratio = 1f)
                    .padding(all = ScoopSpacing.spacing6),
            )
        }
    }
}
