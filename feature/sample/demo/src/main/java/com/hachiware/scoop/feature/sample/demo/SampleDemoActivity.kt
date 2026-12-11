package com.hachiware.scoop.feature.sample.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.hachiware.scoop.feature.sample.api.SampleKey
import com.hachiware.scoop.feature.sample.impl.registerSampleScreen
import dagger.hilt.android.AndroidEntryPoint

/**
 * 샘플 피처를 단독 실행하는 데모 앱의 런처 Activity.
 *
 * Android Studio에서 `:feature:sample:demo`를 실행하면 [SampleKey]를 첫 목적지로 사용한다.
 * 초기 ID는 이곳에서 정하고 화면은 본 앱과 같은 [registerSampleScreen]으로 연결한다.
 * 다른 ID의 진입을 확인하려면 아래 `sampleId` 값을 바꾼 뒤 데모 앱을 새로 시작한다.
 */
@AndroidEntryPoint
class SampleDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState = savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val backStack = rememberNavBackStack(
                elements = listOf(element = SampleKey(sampleId = "demo-001")).toTypedArray(),
            )
            NavDisplay(
                backStack = backStack,
                entryDecorators = buildList {
                    add(element = rememberSaveableStateHolderNavEntryDecorator())
                    add(element = rememberViewModelStoreNavEntryDecorator())
                },
                entryProvider = entryProvider { registerSampleScreen(onClickBack = ::finish) },
            )
        }
    }
}
