package com.hachiware.scoop.feature.mypage.demo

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
import com.hachiware.scoop.feature.mypage.api.MyPageKey
import com.hachiware.scoop.feature.mypage.impl.navigation.registerMyPageGraph
import dagger.hilt.android.AndroidEntryPoint

/** 데모에서만 계정 요청 성공을 모의한다. 로그인 피처로 나가는 지점에서 데모를 종료한다. */
@AndroidEntryPoint
class MyPageDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState = savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT),
        )
        setContent {
            val backStack = rememberNavBackStack(elements = listOf(element = MyPageKey).toTypedArray())
            NavDisplay(
                backStack = backStack,
                entryDecorators = buildList {
                    add(element = rememberSaveableStateHolderNavEntryDecorator())
                    add(element = rememberViewModelStoreNavEntryDecorator())
                },
                entryProvider = entryProvider {
                    registerMyPageGraph(
                        navigate = { key ->
                            if (backStack.lastOrNull() == MyPageKey) {
                                backStack.add(element = key)
                            }
                        },
                        resetSession = { key ->
                            backStack.clear()
                            backStack.add(element = key)
                        },
                        onBackClick = {
                            if (backStack.size > 1) {
                                backStack.removeAt(index = backStack.lastIndex)
                            } else {
                                finish()
                            }
                        },
                        onLoginClick = ::finish,
                    )
                },
            )
        }
    }
}
