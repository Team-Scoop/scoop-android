package com.hachiware.scoop.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavKeySerializer
import androidx.savedstate.compose.serialization.serializers.MutableStateSerializer

/**
 * 스플래시 등 초기 진입 경로와 탑레벨 탭별 다중 백 스택을 생성하고 복원한다.
 *
 * 각 탑레벨 탭은 독립적인 [NavBackStack]을 가지므로, 다른 탭으로 이동했다가 돌아와도
 * 이전 탭의 하위 화면 스택과 상태가 유지된다.
 */
@Composable
internal fun rememberScoopNavigationState(
    startRoute: NavKey,
    homeRoute: NavKey,
    topLevelRoutes: Set<NavKey>,
): ScoopNavigationState {
    val activeRootRoute = rememberSerializable(
        startRoute,
        homeRoute,
        topLevelRoutes,
        serializer = MutableStateSerializer(
            valueSerializer = NavKeySerializer(),
        ),
    ) {
        mutableStateOf(value = startRoute)
    }

    val allRootRoutes = remember(startRoute, topLevelRoutes) {
        topLevelRoutes + startRoute
    }

    val backStacks = allRootRoutes.associateWith { key ->
        rememberNavBackStack(
            elements = listOf(element = key).toTypedArray(),
        )
    }

    // 화면을 회전해도 내려가 있던 바텀 바가 다시 올라왔다 내려가지 않도록 저장한다.
    val bottomBarVisibilities = topLevelRoutes.associateWith {
        rememberSaveable { mutableStateOf(value = true) }
    }

    return remember(startRoute, homeRoute, topLevelRoutes) {
        ScoopNavigationState(
            startRoute = startRoute,
            homeRoute = homeRoute,
            topLevelRoutes = topLevelRoutes,
            activeRootRoute = activeRootRoute,
            backStacks = backStacks,
            bottomBarVisibilities = bottomBarVisibilities,
        )
    }
}

internal class ScoopNavigationState(
    val startRoute: NavKey,
    val homeRoute: NavKey,
    val topLevelRoutes: Set<NavKey>,
    activeRootRoute: MutableState<NavKey>,
    val backStacks: Map<NavKey, NavBackStack<NavKey>>,
    private val bottomBarVisibilities: Map<NavKey, MutableState<Boolean>>,
) {
    var activeRootRoute: NavKey by activeRootRoute
        private set

    val currentDestination: NavKey?
        get() = backStacks[activeRootRoute]?.lastOrNull()

    /** 탭의 첫 화면이고, 그 화면이 [setBottomBarVisible]로 바텀 바를 내리지 않았으면 `true`다. */
    val shouldShowBottomBar: Boolean
        get() = bottomBarVisibilities[currentDestination]?.value ?: false

    private val stacksInUse: List<NavKey>
        get() = if (activeRootRoute in topLevelRoutes && activeRootRoute != homeRoute) {
            listOf(homeRoute, activeRootRoute)
        } else {
            listOf(element = activeRootRoute)
        }

    /**
     * 탭의 첫 화면이 선택 모드 등으로 바텀 바를 내리거나 다시 올린다.
     * 탭마다 따로 기억하므로 다른 탭의 바텀 바에는 영향을 주지 않는다.
     */
    fun setBottomBarVisible(route: NavKey, visible: Boolean) {
        bottomBarVisibilities[route]?.value = visible
    }

    fun navigate(route: NavKey) {
        if (route in topLevelRoutes) {
            activeRootRoute = route
        } else {
            backStacks[activeRootRoute]?.add(element = route)
        }
    }

    /**
     * 스플래시·인증 등 초기 진입 플로우를 마치고 [route]로 전환한다.
     * 이전 초기 진입 스택을 비워 뒤로가기로 스플래시에 다시 돌아가지 않도록 한다.
     */
    fun navigateClearingStart(route: NavKey) {
        if (route in topLevelRoutes) {
            // 재로그인에 성공한 뒤에만 비워 둔 탭의 첫 화면을 다시 만든다.
            topLevelRoutes.forEach { root ->
                val stack = backStacks.getValue(key = root)
                if (stack.isEmpty()) stack.add(element = root)
            }
            activeRootRoute = route
        } else {
            val startStack = backStacks[startRoute] ?: return
            startStack.clear()
            startStack.add(element = route)
            activeRootRoute = startRoute
        }
    }

    /** 이전 계정의 ViewModel과 화면 상태가 남지 않도록 탭의 첫 화면까지 제거한다. */
    fun resetSession(route: NavKey) {
        topLevelRoutes.forEach { root ->
            backStacks.getValue(key = root).clear()
            setBottomBarVisible(route = root, visible = true)
        }
        navigateClearingStart(route = route)
    }

    fun goBack() {
        val currentStack = backStacks[activeRootRoute] ?: return
        if (currentStack.size > 1) {
            currentStack.removeAt(index = currentStack.lastIndex)
        } else if (activeRootRoute in topLevelRoutes && activeRootRoute != homeRoute) {
            activeRootRoute = homeRoute
        }
    }

    /** 현재 보이지 않는 탭까지 포함해 루트별 엔트리를 만든다. */
    @Composable
    fun rememberEntriesByRoot(
        entryProvider: (NavKey) -> NavEntry<NavKey>,
    ): Map<NavKey, List<NavEntry<NavKey>>> =
        backStacks.mapValues { (_, stack) ->
            val decorators = buildList {
                add(element = rememberSaveableStateHolderNavEntryDecorator<NavKey>())
                add(element = rememberViewModelStoreNavEntryDecorator())
            }
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = decorators,
                entryProvider = entryProvider,
            )
        }

    /** [rememberEntriesByRoot]의 결과에서 현재 뒤로가기 경로에 해당하는 엔트리만 이어 붙인다. */
    fun entriesInUse(
        entriesByRoot: Map<NavKey, List<NavEntry<NavKey>>>,
    ): List<NavEntry<NavKey>> =
        stacksInUse.flatMap { route -> entriesByRoot[route].orEmpty() }
}
