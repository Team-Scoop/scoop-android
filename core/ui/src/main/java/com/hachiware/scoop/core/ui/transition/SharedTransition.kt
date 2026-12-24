package com.hachiware.scoop.core.ui.transition

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.navigation3.ui.LocalNavAnimatedContentScope

/** 화면 사이에 요소를 이으려면 호스트가 `NavDisplay`를 `SharedTransitionLayout`으로 감싸 제공한다. */
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

/** 탭을 옮겨도 브랜드 탑바가 화면과 함께 밀리지 않도록 잇는 키. */
const val BrandTopBarSharedKey: String = "brand-top-bar"

/** 가져오기 화면에서 저장한 객체와 스티커 목록의 칸을 잇는 키. */
fun myStickerSharedKey(stickerId: String): String = "my-sticker-$stickerId"

/**
 * 같은 [key]를 가진 다른 화면의 요소와 위치·크기를 잇는다.
 * 호스트가 [LocalSharedTransitionScope]를 제공하지 않으면 아무것도 하지 않는다.
 */
@Composable
fun Modifier.navSharedBounds(key: String): Modifier {
    val transitionScope = LocalSharedTransitionScope.current ?: return this
    val visibilityScope = LocalNavAnimatedContentScope.current
    return with(receiver = transitionScope) {
        this@navSharedBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = visibilityScope,
        )
    }
}

/**
 * 같은 [key]를 가진 다른 화면의 같은 요소를 하나로 이어, 화면이 바뀌는 동안에도 제자리에 둔다.
 * 호스트가 [LocalSharedTransitionScope]를 제공하지 않으면 아무것도 하지 않는다.
 */
@Composable
fun Modifier.navSharedElement(key: String): Modifier {
    val transitionScope = LocalSharedTransitionScope.current ?: return this
    val visibilityScope = LocalNavAnimatedContentScope.current
    return with(receiver = transitionScope) {
        this@navSharedElement.sharedElement(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = visibilityScope,
        )
    }
}
