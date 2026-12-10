package com.hachiware.scoop.feature.splash.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography

@Composable
internal fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = ScoopColors.bgBase),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Scoop",
            color = ScoopColors.brandDefault,
            style = ScoopTypography.title1,
        )
    }
}
