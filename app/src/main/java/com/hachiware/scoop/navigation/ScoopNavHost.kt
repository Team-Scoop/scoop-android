package com.hachiware.scoop.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.hachiware.scoop.feature.edit.impl.registerEditScreen
import com.hachiware.scoop.feature.sample.impl.registerSampleScreen
import kotlinx.serialization.Serializable

@Serializable
internal data object StartDestination : NavKey

/**
 * 단일 Activity의 백 스택을 관리하고 각 피처의 화면을 [NavDisplay]에 등록한다.
 *
 * 피처 화면은 상태 바와 하단 시스템 내비게이션 바 뒤까지 그린다.
 * 인셋이 필요한 요소에만 여백을 적용한다. 예를 들어 상단 버튼에는
 * `Modifier.statusBarsPadding()`, 하단 버튼에는 `Modifier.navigationBarsPadding()`을 사용한다.
 *
 * `:feature:sample:api`의 [com.hachiware.scoop.feature.sample.api.SampleKey]는 화면에
 * 전달할 ID를 선언한다. `:feature:sample:impl`의 [registerSampleScreen]은 이 키를
 * 화면과 연결한다. 새 피처도 아래 `entryProvider`에 등록 함수를 추가한다.
 *
 * 다른 화면에서 샘플을 열 때는 그 화면의 선택 콜백에서 호스트가 ID를 전달한다.
 *
 * ```kotlin
 * // import com.hachiware.scoop.feature.sample.api.SampleKey
 * val onSampleSelected: (String) -> Unit = { id -> backStack.add(element = SampleKey(sampleId = id)) }
 * ```
 */
@Composable
internal fun ScoopNavHost() {
    val backStack = rememberNavBackStack(
        elements = listOf(element = StartDestination).toTypedArray(),
    )

    NavDisplay(
        backStack = backStack,
        entryDecorators = buildList {
            add(element = rememberSaveableStateHolderNavEntryDecorator())
            add(element = rememberViewModelStoreNavEntryDecorator())
        },
        modifier = Modifier.fillMaxSize(),
        entryProvider = entryProvider {
            // 첫 피처 화면이 정해지면 이 임시 목적지를 교체한다.
            entry<StartDestination> {}
            registerSampleScreen()
            registerEditScreen(onBackClick = { backStack.removeLastOrNull() })
        },
    )
}
