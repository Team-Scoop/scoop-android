package com.hachiware.scoop.feature.edit.demo

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.hachiware.scoop.core.ui.transition.LocalSharedTransitionScope
import com.hachiware.scoop.feature.edit.impl.registerEditScreen
import com.hachiware.scoop.feature.intake.api.IntakeKey
import com.hachiware.scoop.feature.intake.impl.registerIntakeScreen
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
            SharedTransitionLayout {
                CompositionLocalProvider(value = LocalSharedTransitionScope provides this) {
                    NavDisplay(
                        backStack = backStack,
                        entryDecorators = buildList {
                            add(element = rememberSaveableStateHolderNavEntryDecorator())
                            add(element = rememberViewModelStoreNavEntryDecorator())
                        },
                        entryProvider = entryProvider {
                            entry<PhotoPickKey> {
                                PhotoPickScreen(
                                    onPhotoPicked = { editKey -> backStack.add(element = editKey) },
                                )
                            }
                            registerEditScreen(
                                onBackClick = { backStack.removeLastOrNull() },
                                onStickerImagePicked = { imageUri ->
                                    if (backStack.lastOrNull() !is IntakeKey) {
                                        backStack.add(element = IntakeKey(imageUri = imageUri))
                                    }
                                },
                            )
                            registerIntakeScreen(
                                onBackClick = { backStack.removeLastOrNull() },
                                onStickerSaved = { backStack.removeLastOrNull() },
                            )
                        },
                    )
                }
            }
        }
    }
}
