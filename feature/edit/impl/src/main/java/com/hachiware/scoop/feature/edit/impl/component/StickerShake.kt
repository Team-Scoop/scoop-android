package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sign

/** 이보다 짧게 오간 움직임은 손떨림으로 보고 세지 않는다. */
internal val ShakeMinSwing = 12.dp

private const val ShakeWindowMillis = 600L
private const val ShakeTurns = 3

/** 털기로 인정하기 한 번 전부터 터는 중으로 본다. 위치를 맞추려고 한 번 되돌아오는 움직임은 제외한다. */
private const val SwingingTurns = ShakeTurns - 1

/**
 * 끄는 손가락이 가로나 세로로 짧은 시간 안에 여러 번 오가면 터는 것으로 본다.
 * 자석에 붙은 스티커 위치가 아니라 손가락 이동량을 받는다.
 */
internal class StickerShakeDetector(minSwingPx: Float) {
    private val x = ShakeAxis(minSwing = minSwingPx)
    private val y = ShakeAxis(minSwing = minSwingPx)

    val isSwinging: Boolean get() = maxOf(a = x.turnCount, b = y.turnCount) >= SwingingTurns

    val isShaken: Boolean get() = maxOf(a = x.turnCount, b = y.turnCount) >= ShakeTurns

    fun move(delta: Offset, uptimeMillis: Long) {
        x.move(delta = delta.x, uptimeMillis = uptimeMillis)
        y.move(delta = delta.y, uptimeMillis = uptimeMillis)
    }

    fun reset() {
        x.reset()
        y.reset()
    }
}

private class ShakeAxis(private val minSwing: Float) {
    private var position = 0f

    /** 지금 방향으로 가장 멀리 간 위치다. 여기서 [minSwing]만큼 되돌아오면 방향이 바뀐 것이다. */
    private var farthest = 0f
    private var direction = 0f
    private val turns = ArrayDeque<Long>()

    val turnCount: Int get() = turns.size

    fun move(delta: Float, uptimeMillis: Long) {
        position += delta
        while (turns.isNotEmpty() && uptimeMillis - turns.first() > ShakeWindowMillis) {
            turns.removeFirst()
        }
        val distance = position - farthest
        when {
            direction != 0f && distance * direction >= 0f -> farthest = position
            abs(x = distance) >= minSwing -> {
                if (direction != 0f) turns.addLast(element = uptimeMillis)
                direction = sign(x = distance)
                farthest = position
            }
        }
    }

    fun reset() {
        position = 0f
        farthest = 0f
        direction = 0f
        turns.clear()
    }
}
