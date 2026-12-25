package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import coil3.compose.AsyncImage
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopStickerCard
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing

private const val StickerColumnCount = 3

/**
 * 그리드에 놓는 스티커 한 칸.
 *
 * @property imageModel Coil에 넘기는 이미지. 보관한 스티커는 URL, 나만의 스티커는 파일이다.
 * @property name 미리보기에 적는 이름. 나만의 스티커는 이름이 없다.
 */
internal data class ArchiveStickerItem(
    val key: String,
    val imageModel: Any,
    val contentDescription: String,
    val name: String? = null,
)

/** 스티커 탭의 3열 목록. */
@Composable
internal fun ArchiveStickerGrid(
    stickers: List<ArchiveStickerItem>,
    isSelectionMode: Boolean,
    selectedKeys: Set<String>,
    onStickerClick: (String) -> Unit,
    onStickerLongClick: (String) -> Unit,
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
            val selected = sticker.key in selectedKeys
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                ScoopStickerCard(
                    onClick = { onStickerClick(sticker.key) },
                    selected = selected,
                    onLongClick = { onStickerLongClick(sticker.key) },
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = sticker.imageModel,
                            contentDescription = sticker.contentDescription,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(all = ScoopSpacing.spacing6),
                        )
                        AnimatedVisibility(
                            visible = isSelectionMode,
                            modifier = Modifier
                                .align(alignment = Alignment.TopStart)
                                .padding(all = ScoopSpacing.spacing4),
                            enter = fadeIn(animationSpec = tween(durationMillis = ArchiveSelectionFadeMillis)),
                            exit = fadeOut(animationSpec = tween(durationMillis = ArchiveSelectionFadeMillis)),
                        ) {
                            ArchiveSelectionIndicator(selected = selected)
                        }
                    }
                }
            }
        }
    }
}
