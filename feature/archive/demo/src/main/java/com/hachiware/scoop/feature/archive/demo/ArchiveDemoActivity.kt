package com.hachiware.scoop.feature.archive.demo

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
import com.hachiware.scoop.feature.archive.api.ArchiveKey
import com.hachiware.scoop.feature.archive.impl.registerArchiveScreen
import dagger.hilt.android.AndroidEntryPoint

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
            NavDisplay(
                backStack = backStack,
                entryDecorators = buildList {
                    add(element = rememberSaveableStateHolderNavEntryDecorator())
                    add(element = rememberViewModelStoreNavEntryDecorator())
                },
                // 데모에는 바텀 바가 없어 표시 여부 콜백은 받지 않는다.
                entryProvider = entryProvider {
                    registerArchiveScreen()
                },
            )
        }
    }
}
