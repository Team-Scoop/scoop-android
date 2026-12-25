package com.hachiware.scoop.feature.archive.impl

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.ui.transition.BrandTopBarSharedKey
import com.hachiware.scoop.core.ui.transition.navSharedElement
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerListHeader
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTabRow
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTemplateListHeader
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTopBar
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveStickerFilter
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveTab
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveUiState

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
                .padding(paddingValues = innerPadding)
                .padding(bottom = ScoopBottomBarDefaults.ReservedBottomSpace),
        ) {
            ArchiveTabRow(
                selectedTab = uiState.selectedTab,
                onTabClick = onTabClick,
            )

            AnimatedContent(
                targetState = uiState.selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ArchiveTabContent",
            ) { tab ->
                Column {
                    VerticalSpacer(height = ScoopSpacing.spacing16)
                    when (tab) {
                        ArchiveTab.Sticker -> ArchiveStickerListHeader(
                            selectedFilter = uiState.stickerFilter,
                            sortOrder = uiState.stickerSortOrder,
                            onFilterClick = onStickerFilterClick,
                            onSortClick = onSortClick,
                        )

                        ArchiveTab.Template -> ArchiveTemplateListHeader(
                            templateCount = uiState.templateCount,
                            sortOrder = uiState.templateSortOrder,
                            onSortClick = onSortClick,
                        )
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
