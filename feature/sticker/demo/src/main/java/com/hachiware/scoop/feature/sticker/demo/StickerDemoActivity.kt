package com.hachiware.scoop.feature.sticker.demo

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.hachiware.scoop.feature.sticker.api.StickerCategoryDetailKey
import com.hachiware.scoop.feature.sticker.api.StickerKey
import com.hachiware.scoop.feature.sticker.api.StickerTabListKey
import com.hachiware.scoop.feature.sticker.api.StickerTabStickerDetailKey
import com.hachiware.scoop.feature.sticker.api.StickerTabTemplateDetailKey
import com.hachiware.scoop.feature.sticker.impl.registerStickerScreen
import dagger.hilt.android.AndroidEntryPoint

/**
 * 스티커 피처를 단독 실행하는 데모 앱의 런처 Activity.
 *
 * Android Studio에서 `:feature:sticker:demo`를 실행하면 [StickerKey]를 첫 목적지로 사용한다.
 */
@AndroidEntryPoint
class StickerDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState = savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT),
        )
        setContent {
            val backStack = rememberNavBackStack(
                elements = listOf(element = StickerKey).toTypedArray(),
            )
            val dialogSceneStrategy = remember { DialogSceneStrategy<NavKey>() }
            val currentDestination = backStack.lastOrNull()
            val isStickerDetailOverlay = currentDestination is StickerTabStickerDetailKey ||
                currentDestination is StickerTabTemplateDetailKey
            NavDisplay(
                backStack = backStack,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        other = if (isStickerDetailOverlay) {
                            Modifier.blur(radius = 8.dp)
                        } else {
                            Modifier
                        },
                    ),
                entryDecorators = buildList {
                    add(element = rememberSaveableStateHolderNavEntryDecorator())
                    add(element = rememberViewModelStoreNavEntryDecorator())
                },
                sceneStrategies = listOf(element = dialogSceneStrategy),
                entryProvider = entryProvider {
                    registerStickerScreen(
                        onCategoryClick = { categoryApiValue ->
                            backStack.add(
                                element = StickerCategoryDetailKey(categoryApiValue = categoryApiValue),
                            )
                        },
                        onBackClick = {
                            if (backStack.size > 1) {
                                backStack.removeAt(index = backStack.lastIndex)
                            }
                        },
                        onTemplateClick = { keyword ->
                            backStack.add(element = StickerTabTemplateDetailKey(keyword = keyword))
                        },
                        onStickerClick = { name, imageResId ->
                            backStack.add(
                                element = StickerTabStickerDetailKey(
                                    name = name,
                                    imageResId = imageResId,
                                ),
                            )
                        },
                        onStickerUrlClick = { stickerId, name, imageUrl ->
                            backStack.add(
                                element = StickerTabStickerDetailKey(
                                    stickerId = stickerId,
                                    name = name,
                                    imageUrl = imageUrl,
                                ),
                            )
                        },
                        detailMetadata = DialogSceneStrategy.dialog(
                            dialogProperties = DialogProperties(
                                usePlatformDefaultWidth = false,
                                decorFitsSystemWindows = false,
                            ),
                        ),
                    )
                },
            )
        }
    }
}
