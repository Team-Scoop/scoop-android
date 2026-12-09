package com.hachiware.scoop.feature.edit.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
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

/**
 * 편집 피처를 단독 실행하는 데모 앱의 런처 Activity.
 *
 * Android Studio에서 `:feature:edit:demo`를 실행하면 [EditKey]를 첫 목적지로 사용한다.
 * 화면은 본 앱과 같은 [registerEditScreen]으로 연결한다.
 */
@AndroidEntryPoint
class EditDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState = savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val backStack = rememberNavBackStack(elements = arrayOf(EditKey))
            NavDisplay(
                backStack = backStack,
                entryDecorators = buildList {
                    add(element = rememberSaveableStateHolderNavEntryDecorator())
                    add(element = rememberViewModelStoreNavEntryDecorator())
                },
                entryProvider = entryProvider { registerEditScreen() },
            )
        }
    }
}
