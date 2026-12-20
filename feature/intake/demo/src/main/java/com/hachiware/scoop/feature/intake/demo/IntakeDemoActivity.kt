package com.hachiware.scoop.feature.intake.demo

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.hachiware.scoop.feature.intake.api.IntakeKey
import com.hachiware.scoop.feature.intake.impl.registerIntakeScreen
import dagger.hilt.android.AndroidEntryPoint

/**
 * 스티커 가져오기 피처를 단독 실행하는 데모 앱의 런처 Activity.
 *
 * Android Studio에서 `:feature:intake:demo`를 실행하면 [IntakeKey]를 첫 목적지로 사용한다.
 */
@AndroidEntryPoint
class IntakeDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState = savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT),
        )
        setContent {
            val backStack = rememberNavBackStack(
                elements = listOf(element = IntakeKey()).toTypedArray(),
            )
            NavDisplay(
                backStack = backStack,
                entryDecorators = buildList {
                    add(element = rememberSaveableStateHolderNavEntryDecorator())
                    add(element = rememberViewModelStoreNavEntryDecorator())
                },
                // 데모에는 스티커 목록이 없어 저장하면 종료한다.
                entryProvider = entryProvider {
                    registerIntakeScreen(onBackClick = ::finish, onStickerSaved = ::finish)
                },
            )
        }
    }
}
