package com.hachiware.scoop.feature.sticker.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.feature.sticker.impl.contract.StickerUiState

/** 스티커 탭 화면을 그린다. */
@Composable
internal fun StickerScreen(uiState: StickerUiState) {
    Scaffold(
        containerColor = ScoopColors.bgBase,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color = ScoopColors.bgBase)
                .padding(paddingValues = innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "스티커",
                color = ScoopColors.textPrimary,
                style = ScoopTypography.heading1,
            )
        }
    }
}
