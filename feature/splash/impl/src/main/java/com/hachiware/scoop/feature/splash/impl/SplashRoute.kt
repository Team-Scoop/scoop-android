package com.hachiware.scoop.feature.splash.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.splash.api.SplashKey
import kotlinx.coroutines.delay

/** 본 앱과 데모 앱이 같은 스플래시 목적지를 등록한다. */
fun EntryProviderScope<NavKey>.registerSplashScreen(onFinished: () -> Unit) {
    entry<SplashKey> {
        SplashRoute(onFinished = onFinished)
    }
}

@Composable
private fun SplashRoute(onFinished: () -> Unit) {
    LaunchedEffect(key1 = Unit) {
        delay(timeMillis = 3_000L)
        onFinished()
    }

    SplashScreen()
}
