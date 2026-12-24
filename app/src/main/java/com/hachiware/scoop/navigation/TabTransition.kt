package com.hachiware.scoop.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.Scene

private const val TabTransitionMillis = 250
private const val TabFadeOutMillis = 75
private const val TabSlideFraction = 0.1f

/**
 * 탭 사이의 이동이면 바텀 바에 놓인 순서대로 좌우로 밀리는 전환을, 아니면 `null`을 반환한다.
 *
 * 홈 스택이 항상 맨 아래에 있어 홈으로 가는 이동은 pop, 나머지 탭 이동은 push로 처리된다.
 * push와 pop으로는 방향을 알 수 없으므로 두 화면이 속한 탭의 순서를 비교한다.
 */
internal fun AnimatedContentTransitionScope<Scene<NavKey>>.tabTransitionOrNull(
    tabs: List<NavKey>,
    entriesByRoot: Map<NavKey, List<NavEntry<NavKey>>>,
): ContentTransform? {
    val initialIndex = initialState.tabIndex(tabs = tabs, entriesByRoot = entriesByRoot)
    val targetIndex = targetState.tabIndex(tabs = tabs, entriesByRoot = entriesByRoot)
    if (initialIndex < 0 || targetIndex < 0 || initialIndex == targetIndex) return null

    val direction = if (targetIndex > initialIndex) 1 else -1
    val enter = slideInHorizontally(
        animationSpec = tween(durationMillis = TabTransitionMillis, easing = FastOutSlowInEasing),
        initialOffsetX = { fullWidth -> (direction * fullWidth * TabSlideFraction).toInt() },
    ) + fadeIn(
        animationSpec = tween(
            durationMillis = TabTransitionMillis - TabFadeOutMillis,
            delayMillis = TabFadeOutMillis,
            easing = LinearEasing,
        ),
    )
    val exit = slideOutHorizontally(
        animationSpec = tween(durationMillis = TabTransitionMillis, easing = FastOutSlowInEasing),
        targetOffsetX = { fullWidth -> (-direction * fullWidth * TabSlideFraction).toInt() },
    ) + fadeOut(
        animationSpec = tween(durationMillis = TabFadeOutMillis, easing = LinearEasing),
    )
    return enter togetherWith exit
}

/** 화면이 속한 탭의 순서. 탭에 속하지 않거나 스택에서 이미 빠진 화면이면 -1이다. */
private fun Scene<NavKey>.tabIndex(
    tabs: List<NavKey>,
    entriesByRoot: Map<NavKey, List<NavEntry<NavKey>>>,
): Int {
    val contentKey = entries.lastOrNull()?.contentKey ?: return -1
    return tabs.indexOfFirst { tab ->
        entriesByRoot[tab].orEmpty().any { entry -> entry.contentKey == contentKey }
    }
}
