package com.hachiware.scoop.feature.splash.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.hachiware.scoop.core.resource.R
import com.hachiware.scoop.feature.splash.api.SplashKey

/** 본 앱과 데모 앱이 같은 스플래시 목적지를 등록한다. */
fun EntryProviderScope<NavKey>.registerSplashScreen(onFinished: () -> Unit) {
    entry<SplashKey> {
        SplashRoute(onFinished = onFinished)
    }
}

@Composable
private fun SplashRoute(onFinished: () -> Unit) {
    val composition by rememberLottieComposition(
        spec = LottieCompositionSpec.RawRes(resId = R.raw.lottie_scoop_splash),
    )
    val playback = rememberLottieAnimatable()
    val finished by rememberUpdatedState(newValue = onFinished)

    LaunchedEffect(key1 = composition) {
        val animation = composition ?: return@LaunchedEffect
        playback.animate(composition = animation, iterations = 1)
        finished()
    }

    SplashScreen(
        composition = composition,
        progress = { playback.progress },
    )
}
