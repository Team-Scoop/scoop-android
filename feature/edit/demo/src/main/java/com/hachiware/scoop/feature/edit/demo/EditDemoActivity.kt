package com.hachiware.scoop.feature.edit.demo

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
import com.hachiware.scoop.feature.edit.api.EditKey
import com.hachiware.scoop.feature.edit.impl.registerEditScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EditDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState = savedInstanceState)
        // 다크 모드는 아직 지원하지 않으므로 시스템 설정과 무관하게 라이트 시스템 바로 고정한다.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            ),
        )
        setContent {
            val backStack = rememberNavBackStack(elements = arrayOf(PhotoPickKey))
            NavDisplay(
                backStack = backStack,
                entryDecorators = buildList {
                    add(element = rememberSaveableStateHolderNavEntryDecorator())
                    add(element = rememberViewModelStoreNavEntryDecorator())
                },
                entryProvider = entryProvider {
                    entry<PhotoPickKey> {
                        PhotoPickScreen(
                            onPhotoPicked = { imageUri ->
                                backStack.add(element = EditKey(imageUri = imageUri))
                            },
                        )
                    }
                    registerEditScreen(onBackClick = { backStack.removeLastOrNull() })
                },
            )
        }
    }
}
