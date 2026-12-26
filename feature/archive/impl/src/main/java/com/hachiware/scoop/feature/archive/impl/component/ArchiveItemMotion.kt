package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset

private const val ItemSlideMillis = 300
private const val ItemFadeInMillis = 200

/** 되돌아온 칸이 나타나기까지의 대기 시간. 다른 칸이 자리를 비키기 시작한 뒤에 나타나게 한다. */
private const val ItemFadeInDelayMillis = 100

private val ItemSlideSpec: FiniteAnimationSpec<IntOffset> =
    tween(durationMillis = ItemSlideMillis, easing = ArchiveSlideEasing)
private val ItemFadeInSpec: FiniteAnimationSpec<Float> =
    tween(durationMillis = ItemFadeInMillis, delayMillis = ItemFadeInDelayMillis)
private val ItemFadeOutSpec: FiniteAnimationSpec<Float> =
    tween(durationMillis = ArchiveSelectionFadeMillis)
private val ItemSnapSpec: FiniteAnimationSpec<IntOffset> = snap()

/**
 * 항목이 빠지거나 되돌아올 때 칸을 움직일지 여부. [orderKey]가 바뀐 때에는 움직이지 않고 바로 바꾼다.
 *
 * 항목이 되돌아오면 보던 항목을 따라가지 않고 스크롤 위치를 지켜, 되돌아온 칸이 화면 위로 숨지 않게 한다.
 */
@Composable
internal fun rememberItemMotionEnabled(
    state: LazyGridState,
    orderKey: Any,
    itemCount: Int,
): Boolean {
    // 값을 적을 때 다시 구성되지 않도록 상태가 아닌 객체에 담는다.
    val applied = remember { AppliedItems(orderKey = orderKey, itemCount = itemCount) }
    val isOrderKept = applied.orderKey == orderKey
    SideEffect {
        if (isOrderKept && itemCount > applied.itemCount) {
            state.requestScrollToItem(
                index = state.firstVisibleItemIndex,
                scrollOffset = state.firstVisibleItemScrollOffset,
            )
        }
        applied.orderKey = orderKey
        applied.itemCount = itemCount
    }
    return isOrderKept
}

private class AppliedItems(var orderKey: Any, var itemCount: Int)

/** 목록에서 칸이 사라지고 나타나고 자리를 옮기는 움직임. 배치와 그리기 단계에서만 움직인다. */
internal fun LazyGridItemScope.archiveItemMotion(enabled: Boolean): Modifier =
    if (enabled) {
        Modifier.animateItem(
            fadeInSpec = ItemFadeInSpec,
            placementSpec = ItemSlideSpec,
            fadeOutSpec = ItemFadeOutSpec,
        )
    } else {
        // 다음 삭제가 지금 자리에서 움직이기 시작하도록, 움직임을 빼지 않고 바로 옮기기만 한다.
        Modifier.animateItem(
            fadeInSpec = null,
            placementSpec = ItemSnapSpec,
            fadeOutSpec = null,
        )
    }
