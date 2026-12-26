package com.hachiware.scoop.feature.sticker.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopBrandTopBar
import com.hachiware.scoop.core.ui.transition.BrandTopBarSharedKey
import com.hachiware.scoop.core.ui.transition.navSharedElement
import com.hachiware.scoop.feature.sticker.impl.component.StickerCategoryWheel
import com.hachiware.scoop.feature.sticker.impl.contract.StickerUiState

/** 기존 버전 스티커 탭 화면을 그린다. */
@Composable
internal fun StickerPreviousVerScreen(
    uiState: StickerUiState,
    onCategoryFocused: (Int) -> Unit = {},
    onCategoryClick: (String) -> Unit = {},
    onSearchClick: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            ScoopBrandTopBar(
                onSearchClick = onSearchClick,
                modifier = Modifier.navSharedElement(key = BrandTopBarSharedKey),
            )
        },
        containerColor = ScoopColors.bgBase,
    ) { innerPadding ->
        // TopBar 아래부터 플로팅 BottomBar 위까지 영역으로 다이얼 스크롤을 제한한다.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color = ScoopColors.bgBase)
                .padding(paddingValues = innerPadding)
                .padding(bottom = ScoopBottomBarDefaults.ReservedBottomSpace)
                .clipToBounds(),
        ) {
            StickerCategoryWheel(
                categories = uiState.categories,
                initialIndex = uiState.selectedCategoryIndex,
                onCategoryFocused = onCategoryFocused,
                onCategoryClick = onCategoryClick,
            )
        }
    }
}
