package com.hachiware.scoop.feature.splash.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.hachiware.scoop.feature.splash.api.SplashKey
import com.hachiware.scoop.feature.splash.impl.registerSplashScreen

/** 본 앱의 스플래시를 단독 실행하고 재생 완료 화면을 확인하는 데모 Activity. */
class SplashDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState = savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val backStack = rememberNavBackStack(
                elements = listOf(element = SplashKey).toTypedArray(),
            )
            NavDisplay(
                backStack = backStack,
                entryDecorators = listOf(element = rememberSaveableStateHolderNavEntryDecorator()),
                entryProvider = entryProvider { registerSplashScreen(onFinished = {}) },
            )
        }
    }
}
