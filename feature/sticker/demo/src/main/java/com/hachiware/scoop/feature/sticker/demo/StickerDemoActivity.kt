package com.hachiware.scoop.feature.sticker.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.hachiware.scoop.feature.sticker.api.StickerKey
import com.hachiware.scoop.feature.sticker.api.StickerTabListKey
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
        enableEdgeToEdge()
        setContent {
            val backStack = rememberNavBackStack(
                elements = listOf(element = StickerKey).toTypedArray(),
            )
            NavDisplay(
                backStack = backStack,
                entryDecorators = buildList {
                    add(element = rememberSaveableStateHolderNavEntryDecorator())
                    add(element = rememberViewModelStoreNavEntryDecorator())
                },
                entryProvider = entryProvider {
                    registerStickerScreen(
                        onCategoryClick = { keyword ->
                            backStack.add(element = StickerTabListKey(keyword = keyword))
                        },
                        onBackClick = {
                            if (backStack.size > 1) {
                                backStack.removeAt(index = backStack.lastIndex)
                            }
                        },
                    )
                },
            )
        }
    }
}
