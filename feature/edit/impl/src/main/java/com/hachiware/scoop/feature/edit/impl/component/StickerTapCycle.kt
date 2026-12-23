package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp

/** 첫 탭에서 이만큼까지 떨어진 탭은 같은 곳을 다시 누른 것으로 본다. */
internal val StickerTapCycleRadius = 24.dp

/**
 * 겹친 스티커를 같은 곳에서 거듭 탭하면 위에서부터 차례로 고르고, 맨 아래 다음에는 다시 맨 위를 고른다.
 * 그사이 선택이 바뀌면 이어지지 않는다. 스티커 목록이 바뀌면 새로 만들어 쓴다. 위치는 스티커 레이어 기준 픽셀이다.
 */
internal class StickerTapCycle(private val radiusPx: Float) {
    private var start = Offset.Zero

    /** 고르는 순서이며 맨 위부터 놓인다. */
    var order = emptyList<Long>()
        private set
    private var currentId: Long? = null

    /** 터치를 받은 [touchedId]부터 아래로 이어 간다. [overlappedIds]는 그 자리에서 누를 수 있는 스티커이며 맨 위부터 놓인다. */
    fun start(
        position: Offset,
        touchedId: Long,
        overlappedIds: List<Long>,
    ) {
        start = position
        currentId = touchedId
        // 핸들은 스티커의 터치 영역보다 바깥까지 눌린다.
        order = if (touchedId in overlappedIds) {
            overlappedIds
        } else {
            listOf(element = touchedId) + overlappedIds
        }
    }

    /** 이어지는 탭이면 지금 고른 스티커를, 아니면 null을 반환한다. */
    fun continuedId(
        position: Offset,
        touchedId: Long,
        selectedId: Long?,
    ): Long? = currentId?.takeIf { id ->
        order.size > 1 &&
                touchedId in order &&
                id == selectedId &&
                (position - start).getDistance() <= radiusPx
    }

    /** 다음 스티커로 넘어간다. [continuedId]가 null이 아닐 때만 호출한다. */
    fun next(): Long {
        val id = order[(order.indexOf(element = currentId) + 1) % order.size]
        currentId = id
        return id
    }
}
