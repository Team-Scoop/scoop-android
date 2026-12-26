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
import com.hachiware.scoop.feature.intake.demo.lab.CutoutLabKey
import com.hachiware.scoop.feature.intake.demo.lab.CutoutLabRoute
import com.hachiware.scoop.feature.intake.impl.registerIntakeScreen
import dagger.hilt.android.AndroidEntryPoint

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
                elements = listOf(element = CutoutLabKey).toTypedArray(),
            )
            NavDisplay(
                backStack = backStack,
                entryDecorators = buildList {
                    add(element = rememberSaveableStateHolderNavEntryDecorator())
                    add(element = rememberViewModelStoreNavEntryDecorator())
                },
                entryProvider = entryProvider {
                    entry<CutoutLabKey> {
                        CutoutLabRoute(
                            onLassoClick = {
                                if (backStack.lastOrNull() !is IntakeKey) {
                                    backStack.add(element = IntakeKey())
                                }
                            },
                        )
                    }
                    // 데모에는 스티커 목록이 없어 저장하면 실험 화면으로 돌아간다.
                    registerIntakeScreen(
                        onBackClick = { backStack.removeLastOrNull() },
                        onStickerSaved = { backStack.removeLastOrNull() },
                    )
                },
            )
        }
    }
}
