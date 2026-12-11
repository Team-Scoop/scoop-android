package com.hachiware.scoop.feature.home.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopBrandTopBar
import com.hachiware.scoop.feature.home.impl.contract.HomeUiState

/**
 * 홈 탭 화면을 그린다.
 * 상단 브랜드 탑바는 고정되며, 그 아래 영역은 수직 스크롤이 가능하다.
 */
@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    onSearchClick: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            ScoopBrandTopBar(onSearchClick = onSearchClick)
        },
        containerColor = ScoopColors.bgBase,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(color = ScoopColors.bgBase)
                .padding(paddingValues = innerPadding),
            contentPadding = PaddingValues(bottom = ScoopBottomBarDefaults.ReservedBottomSpace),
        ) {
            // TODO: 홈 탭 섹션 컴포넌트 추가
        }
    }
}
