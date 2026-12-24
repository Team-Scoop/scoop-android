package com.hachiware.scoop.feature.archive.impl

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopBrandTopBar
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.ui.transition.BrandTopBarSharedKey
import com.hachiware.scoop.core.ui.transition.navSharedElement
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveUiState

private val ArchivePreviewImageSize = 160.dp

/** 보관함 탭 화면을 그린다. */
@Composable
internal fun ArchiveScreen(
    uiState: ArchiveUiState,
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color = ScoopColors.bgBase)
                .padding(paddingValues = innerPadding)
                .padding(bottom = ScoopBottomBarDefaults.ReservedBottomSpace),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                uiState.imageResId?.let { imageResId ->
                    Image(
                        painter = painterResource(id = imageResId),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(size = ArchivePreviewImageSize),
                    )
                }

                VerticalSpacer(height = ScoopSpacing.spacing16)

                Text(
                    text = "런칭데이에서 만나요..!",
                    color = ScoopColors.textPrimary,
                    style = ScoopTypography.headline2,
                )
            }
        }
    }
}
