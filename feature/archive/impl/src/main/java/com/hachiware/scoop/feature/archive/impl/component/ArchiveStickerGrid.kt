package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.hachiware.scoop.core.designsystem.component.ScoopStickerCard
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.ui.transition.navSharedBounds

private const val StickerColumnCount = 3

/**
 * 그리드에 놓는 스티커 한 칸.
 *
 * @property imageModel Coil에 넘기는 이미지. 보관한 스티커는 URL, 나만의 스티커는 파일이다.
 * @property name 미리보기에 적는 이름. 나만의 스티커는 이름이 없다.
 * @property aspectRatio 이미지의 너비를 높이로 나눈 비율. 알면 칸 안의 이미지 영역을 비율에 맞춘다.
 * @property sharedKey 다른 화면의 같은 스티커와 잇는 키. 이을 화면이 없으면 `null`이다.
 */
@Immutable
internal data class ArchiveStickerItem(
    val key: String,
    val imageModel: Any,
    val contentDescription: String,
    val name: String? = null,
    val aspectRatio: Float? = null,
    val sharedKey: String? = null,
)

/**
 * 스티커 탭의 3열 목록.
 *
 * @param orderKey 정렬처럼 항목의 순서를 정하는 값. 바뀌면 칸이 움직이지 않고 바로 바뀐다.
 * @param extraBottomPadding 목록 위에 떠 있는 버튼이 마지막 줄을 가리지 않도록 더하는 여백.
 */
@Composable
internal fun ArchiveStickerGrid(
    stickers: List<ArchiveStickerItem>,
    isSelectionMode: Boolean,
    selectedKeys: Set<String>,
    orderKey: Any,
    onStickerClick: (String) -> Unit,
    onStickerLongClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    extraBottomPadding: Dp = 0.dp,
) {
    val isItemMotionEnabled = rememberItemMotionEnabled(
        state = state,
        orderKey = orderKey,
        itemCount = stickers.size,
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(count = StickerColumnCount),
        modifier = modifier.fillMaxSize(),
        state = state,
        contentPadding = PaddingValues(
            start = ScoopLayout.screenPadding,
            end = ScoopLayout.screenPadding,
            bottom = ArchiveDeleteBarReservedSpace + ScoopSpacing.spacing16 + extraBottomPadding,
        ),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing10),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing16),
    ) {
        items(items = stickers, key = { sticker -> sticker.key }) { sticker ->
            StickerCell(
                sticker = sticker,
                isSelectionMode = isSelectionMode,
                selected = sticker.key in selectedKeys,
                onClick = { onStickerClick(sticker.key) },
                onLongClick = { onStickerLongClick(sticker.key) },
                modifier = archiveItemMotion(enabled = isItemMotionEnabled),
            )
        }
    }
}

/** 목록이 바뀌어도 내용이 그대로인 칸은 다시 구성되지 않도록 따로 둔다. */
@Composable
private fun StickerCell(
    sticker: ArchiveStickerItem,
    isSelectionMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        ScoopStickerCard(
            onClick = onClick,
            selected = selected,
            onLongClick = onLongClick,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                StickerImage(
                    sticker = sticker,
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

/** 방금 만든 스티커는 가져오기 화면의 객체가 이 자리로 옮겨 온다. */
@Composable
private fun StickerImage(
    sticker: ArchiveStickerItem,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // 전환이 객체의 모양 그대로 끝나도록 영역을 이미지 비율에 맞춘다.
        val sizeModifier = sticker.aspectRatio
            ?.let { ratio -> Modifier.aspectRatio(ratio = ratio) }
            ?: Modifier.fillMaxSize()
        AsyncImage(
            model = sticker.imageModel,
            contentDescription = sticker.contentDescription,
            modifier = sticker.sharedKey
                ?.let { key -> sizeModifier.navSharedBounds(key = key) }
                ?: sizeModifier,
        )
    }
}
