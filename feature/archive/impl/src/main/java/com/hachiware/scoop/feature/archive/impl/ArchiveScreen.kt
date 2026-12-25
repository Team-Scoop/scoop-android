package com.hachiware.scoop.feature.archive.impl

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.ui.transition.BrandTopBarSharedKey
import com.hachiware.scoop.core.ui.transition.navSharedElement
import com.hachiware.scoop.feature.archive.impl.component.ArchiveDeleteBar
import com.hachiware.scoop.feature.archive.impl.component.ArchiveDeleteConfirmSheet
import com.hachiware.scoop.feature.archive.impl.component.ArchiveSelectionHeader
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerGrid
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerItem
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerListHeader
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTabRow
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTemplateGrid
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTemplateListHeader
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTopBar
import com.hachiware.scoop.feature.archive.impl.component.stickerSortLabel
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveStickerFilter
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveTab
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveUiState
import java.io.File

/** 보관함 탭 화면을 그린다. */
@Composable
internal fun ArchiveScreen(
    uiState: ArchiveUiState,
    topBarTitleProgress: () -> Float = { 1f },
    onTabClick: (ArchiveTab) -> Unit = {},
    onStickerFilterClick: (ArchiveStickerFilter) -> Unit = {},
    onSortClick: () -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onItemLongClick: (String) -> Unit = {},
    onSelectAllClick: () -> Unit = {},
    onSelectionCancel: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onDeleteDismiss: () -> Unit = {},
    onDeleteConfirm: () -> Unit = {},
) {
    // 탭이나 필터를 오가도 각 목록의 스크롤 위치를 지킨다.
    val savedStickerGridState = rememberLazyGridState()
    val myStickerGridState = rememberLazyGridState()
    val templateGridState = rememberLazyGridState()

    val savedStickerItems = remember(key1 = uiState.savedStickers) {
        uiState.savedStickers.map { sticker ->
            ArchiveStickerItem(
                key = sticker.id.toString(),
                imageModel = sticker.imageUrl,
                contentDescription = sticker.name,
            )
        }
    }
    val myStickerItems = remember(key1 = uiState.myStickers) {
        uiState.myStickers.map { sticker ->
            ArchiveStickerItem(
                key = sticker.id,
                imageModel = File(sticker.imagePath),
                contentDescription = "나만의 스티커",
            )
        }
    }

    Scaffold(
        topBar = {
            ArchiveTopBar(
                modifier = Modifier.navSharedElement(key = BrandTopBarSharedKey),
                titleProgress = topBarTitleProgress,
                actionText = if (uiState.isSelectionMode) "취소" else null,
                onActionClick = onSelectionCancel,
            )
        },
        containerColor = ScoopColors.bgBase,
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues = innerPadding),
            ) {
                ArchiveTabRow(
                    selectedTab = uiState.selectedTab,
                    onTabClick = onTabClick,
                )

                AnimatedContent(
                    targetState = uiState.selectedTab,
                    modifier = Modifier.weight(weight = 1f),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "ArchiveTabContent",
                ) { tab ->
                    Column(modifier = Modifier.fillMaxSize()) {
                        VerticalSpacer(height = ScoopSpacing.spacing16)
                        when (tab) {
                            ArchiveTab.Sticker -> {
                                if (uiState.isSelectionMode) {
                                    ArchiveSelectionHeader(
                                        selectedCount = uiState.selectedKeys.size,
                                        isAllSelected = uiState.isAllSelected,
                                        sortLabel = stickerSortLabel(
                                            filter = uiState.stickerFilter,
                                            sortOrder = uiState.stickerSortOrder,
                                        ),
                                        onSelectAllClick = onSelectAllClick,
                                        onSortClick = onSortClick,
                                    )
                                } else {
                                    ArchiveStickerListHeader(
                                        selectedFilter = uiState.stickerFilter,
                                        sortOrder = uiState.stickerSortOrder,
                                        onFilterClick = onStickerFilterClick,
                                        onSortClick = onSortClick,
                                    )
                                }
                                ArchiveStickerGrid(
                                    stickers = when (uiState.stickerFilter) {
                                        ArchiveStickerFilter.Saved -> savedStickerItems
                                        ArchiveStickerFilter.Mine -> myStickerItems
                                    },
                                    isSelectionMode = uiState.isSelectionMode,
                                    selectedKeys = uiState.selectedKeys,
                                    onStickerClick = onItemClick,
                                    onStickerLongClick = onItemLongClick,
                                    state = when (uiState.stickerFilter) {
                                        ArchiveStickerFilter.Saved -> savedStickerGridState
                                        ArchiveStickerFilter.Mine -> myStickerGridState
                                    },
                                )
                            }

                            ArchiveTab.Template -> {
                                if (uiState.isSelectionMode) {
                                    ArchiveSelectionHeader(
                                        selectedCount = uiState.selectedKeys.size,
                                        isAllSelected = uiState.isAllSelected,
                                        sortLabel = uiState.templateSortOrder.label,
                                        onSelectAllClick = onSelectAllClick,
                                        onSortClick = onSortClick,
                                    )
                                } else {
                                    ArchiveTemplateListHeader(
                                        templateCount = uiState.templates.size,
                                        sortOrder = uiState.templateSortOrder,
                                        onSortClick = onSortClick,
                                    )
                                }
                                ArchiveTemplateGrid(
                                    templates = uiState.templates,
                                    isSelectionMode = uiState.isSelectionMode,
                                    selectedKeys = uiState.selectedKeys,
                                    onTemplateClick = onItemClick,
                                    onTemplateLongClick = onItemLongClick,
                                    state = templateGridState,
                                )
                            }
                        }
                    }
                }
            }

            ArchiveDeleteBar(
                visible = uiState.isSelectionMode && uiState.selectedKeys.isNotEmpty(),
                selectedCount = uiState.selectedKeys.size,
                onDeleteClick = onDeleteClick,
                modifier = Modifier.align(alignment = Alignment.BottomCenter),
            )
        }
    }

    if (uiState.isDeleteConfirmVisible) {
        val isMySticker = uiState.selectedTab == ArchiveTab.Sticker &&
            uiState.stickerFilter == ArchiveStickerFilter.Mine
        ArchiveDeleteConfirmSheet(
            itemName = uiState.selectedTab.label,
            itemCount = uiState.selectedKeys.size,
            description = if (isMySticker) "직접 만든 스티커는 삭제하면 복구할 수 없어요" else null,
            onConfirmClick = onDeleteConfirm,
            onDismissRequest = onDeleteDismiss,
        )
    }
}

@Preview(name = "ArchiveScreen")
@Composable
private fun ArchiveScreenPreview() {
    ArchiveScreen(uiState = ArchiveUiState())
}
