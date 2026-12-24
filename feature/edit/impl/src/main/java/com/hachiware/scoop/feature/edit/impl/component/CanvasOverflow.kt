package com.hachiware.scoop.feature.edit.impl.component

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.core.view.WindowCompat
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import kotlinx.coroutines.flow.collectLatest

private const val OutsideDimTransitionMillis = 200

/**
 * 사진이나 스티커가 캔버스 밖으로 나가 있는지 모은다.
 * 제스처 도중에도 리컴포지션 없이 바뀌도록 사진과 스티커가 저마다 판단하는 함수를 등록한다.
 */
@Stable
internal class CanvasOverflowState {
    private val checks = mutableStateMapOf<Long, () -> Boolean>()

    var canvasSize by mutableStateOf(value = IntSize.Zero)
        private set

    val isOverflowing: Boolean by derivedStateOf { checks.values.any { check -> check() } }

    /** 캔버스 밖을 어둡게 한 정도이며 0~1이다. */
    val dimProgress = Animatable(initialValue = 0f)

    fun onCanvasSizeChanged(size: IntSize) {
        canvasSize = size
    }

    fun register(id: Long, isOverflowing: () -> Boolean) {
        checks[id] = isOverflowing
    }

    fun unregister(id: Long) {
        checks.remove(key = id)
    }
}

@Composable
internal fun rememberCanvasOverflowState(): CanvasOverflowState {
    val state = remember { CanvasOverflowState() }
    LaunchedEffect(key1 = state) {
        snapshotFlow { state.isOverflowing }.collectLatest { overflowing ->
            state.dimProgress.animateTo(
                targetValue = if (overflowing) 1f else 0f,
                animationSpec = tween(durationMillis = OutsideDimTransitionMillis),
            )
        }
    }
    return state
}

/** 캔버스 밖을 어둡게 덮는 동안 상태 바 아이콘을 밝게 하고, 그 뒤에는 원래 색으로 되돌린다. */
@Composable
internal fun LightStatusBarIconsWhileDimmed(state: CanvasOverflowState) {
    val window = LocalActivity.current?.window ?: return
    LaunchedEffect(key1 = window, key2 = state) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        val hadDarkIcons = controller.isAppearanceLightStatusBars
        try {
            snapshotFlow { state.isOverflowing }.collect { overflowing ->
                controller.isAppearanceLightStatusBars = hadDarkIcons && !overflowing
            }
        } finally {
            controller.isAppearanceLightStatusBars = hadDarkIcons
        }
    }
}

/**
 * 캔버스를 벗어난 것이 있는 동안 저장되지 않는 바깥을 어둡게 덮어 출력 영역을 보여준다.
 * 캔버스 크기의 요소에 붙이며, 바깥은 부모가 자르는 곳까지 덮는다.
 */
internal fun Modifier.dimOutsideCanvas(state: CanvasOverflowState): Modifier =
    onSizeChanged { size -> state.onCanvasSizeChanged(size = size) }
        .drawWithContent {
            drawContent()
            val progress = state.dimProgress.value
            if (progress == 0f) return@drawWithContent
            // 화면 끝까지 덮도록 캔버스의 긴 변만큼 사방으로 넓힌다.
            val reach = size.maxDimension
            clipRect(clipOp = ClipOp.Difference) {
                drawRect(
                    color = ScoopColors.overlayDimLight,
                    topLeft = Offset(x = -reach, y = -reach),
                    size = Size(width = size.width + reach * 2, height = size.height + reach * 2),
                    alpha = progress,
                )
            }
        }
