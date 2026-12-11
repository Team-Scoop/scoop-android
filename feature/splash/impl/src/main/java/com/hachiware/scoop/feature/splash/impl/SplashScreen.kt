package com.hachiware.scoop.feature.splash.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.compose.LottieAnimation
import com.hachiware.scoop.core.designsystem.color.ScoopColors

@Composable
internal fun SplashScreen(
    composition: LottieComposition?,
    progress: () -> Float,
) {
    LottieAnimation(
        composition = composition,
        progress = progress,
        contentScale = ContentScale.Inside,
        modifier = Modifier
            .fillMaxSize()
            .background(color = ScoopColors.bgBase),
    )
}
