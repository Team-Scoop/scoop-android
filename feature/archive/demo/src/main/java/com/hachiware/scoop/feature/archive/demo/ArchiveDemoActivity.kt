package com.hachiware.scoop.feature.archive.demo

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBar
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarItem
import com.hachiware.scoop.feature.archive.api.ArchiveKey
import com.hachiware.scoop.feature.archive.impl.registerArchiveScreen
import com.hachiware.scoop.feature.edit.api.EditKey
import com.hachiware.scoop.feature.edit.api.EditKeySticker
import com.hachiware.scoop.feature.edit.api.EditStickerPosition
import com.hachiware.scoop.feature.edit.impl.registerEditScreen
import dagger.hilt.android.AndroidEntryPoint
import com.hachiware.scoop.core.resource.R as ResourceR

private const val StickerTab = "sticker"
private const val HomeTab = "home"
private const val ArchiveTab = "archive"

// 본 앱의 바텀 바와 같은 모양이다. 데모에는 보관함만 있어 눌러도 이동하지 않는다.
private val demoBottomBarItems = listOf(
    ScoopBottomBarItem(
        key = StickerTab,
        label = "스티커",
        iconRes = ResourceR.drawable.ic_sticker_tab,
        selectedIconRes = ResourceR.drawable.ic_sticker_tab_fill,
    ),
    ScoopBottomBarItem(
        key = HomeTab,
        label = "홈",
        iconRes = ResourceR.drawable.ic_home,
        selectedIconRes = ResourceR.drawable.ic_home_fill,
    ),
    ScoopBottomBarItem(
        key = ArchiveTab,
        label = "보관함",
        iconRes = ResourceR.drawable.ic_folder_star,
        selectedIconRes = ResourceR.drawable.ic_folder_star_fill,
    ),
)

@AndroidEntryPoint
class ArchiveDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState = savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT),
        )
        setContent {
            val backStack = rememberNavBackStack(
                elements = listOf(element = ArchiveKey).toTypedArray(),
            )
            var isBottomBarVisible by remember { mutableStateOf(value = true) }

            Box(modifier = Modifier.fillMaxSize()) {
                NavDisplay(
                    backStack = backStack,
                    entryDecorators = buildList {
                        add(element = rememberSaveableStateHolderNavEntryDecorator())
                        add(element = rememberViewModelStoreNavEntryDecorator())
                    },
                    entryProvider = entryProvider {
                        registerArchiveScreen(
                            onUseStickerClick = { imageUri, stickerImagePath ->
                                backStack.add(
                                    element = EditKey(
                                        imageUri = imageUri,
                                        stickers = listOf(
                                            element = EditKeySticker(
                                                imagePath = stickerImagePath,
                                                position = EditStickerPosition(x = 0.5f, y = 0.5f),
                                            ),
                                        ),
                                    ),
                                )
                            },
                            onBottomBarVisibilityChange = { visible -> isBottomBarVisible = visible },
                        )
                        // 데모에는 스티커 가져오기가 없어 편집기에서 고른 사진은 쓰지 않는다.
                        registerEditScreen(
                            onBackClick = { backStack.removeLastOrNull() },
                            onStickerImagePicked = {},
                        )
                    },
                )

                AnimatedVisibility(
                    visible = isBottomBarVisible && backStack.lastOrNull() == ArchiveKey,
                    modifier = Modifier.align(alignment = Alignment.BottomCenter),
                    enter = ScoopBottomBarDefaults.EnterTransition,
                    exit = ScoopBottomBarDefaults.ExitTransition,
                ) {
                    ScoopBottomBar(
                        items = demoBottomBarItems,
                        selectedKey = ArchiveTab,
                        onItemClick = {},
                    )
                }
            }
        }
    }
}
