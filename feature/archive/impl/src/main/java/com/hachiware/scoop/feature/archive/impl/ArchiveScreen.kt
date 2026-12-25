package com.hachiware.scoop.feature.archive.impl

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.ui.transition.BrandTopBarSharedKey
import com.hachiware.scoop.core.ui.transition.navSharedElement
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerGrid
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerItem
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerListHeader
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTabRow
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTemplateGrid
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTemplateListHeader
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTopBar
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
    onSelectClick: () -> Unit = {},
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
                actionText = "선택",
                onActionClick = onSelectClick,
            )
        },
        containerColor = ScoopColors.bgBase,
    ) { innerPadding ->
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
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(weight = 1f),
                label = "ArchiveTabContent",
            ) { tab ->
                Column(modifier = Modifier.fillMaxSize()) {
                    VerticalSpacer(height = ScoopSpacing.spacing16)
                    when (tab) {
                        ArchiveTab.Sticker -> {
                            ArchiveStickerListHeader(
                                selectedFilter = uiState.stickerFilter,
                                sortOrder = uiState.stickerSortOrder,
                                onFilterClick = onStickerFilterClick,
                                onSortClick = onSortClick,
                            )
                            when (uiState.stickerFilter) {
                                ArchiveStickerFilter.Saved -> ArchiveStickerGrid(
                                    stickers = savedStickerItems,
                                    state = savedStickerGridState,
                                )

                                ArchiveStickerFilter.Mine -> ArchiveStickerGrid(
                                    stickers = myStickerItems,
                                    state = myStickerGridState,
                                )
                            }
                        }

                        ArchiveTab.Template -> {
                            ArchiveTemplateListHeader(
                                templateCount = uiState.templates.size,
                                sortOrder = uiState.templateSortOrder,
                                onSortClick = onSortClick,
                            )
                            ArchiveTemplateGrid(
                                templates = uiState.templates,
                                state = templateGridState,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "ArchiveScreen")
@Composable
private fun ArchiveScreenPreview() {
    ArchiveScreen(uiState = ArchiveUiState())
}
