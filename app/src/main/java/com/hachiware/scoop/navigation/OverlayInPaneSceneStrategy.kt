package com.hachiware.scoop.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.get
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope

private val OverlayBackgroundBlurRadius = 16.dp

/**
 * 별도 Android Dialog Window를 띄우지 않고, 동일 Compose 트리 안에서
 * 이전 화면을 블러 처리한 뒤 그 위에 오버레이 엔트리를 겹쳐 그리는 [Scene].
 */
internal data class OverlayInPaneScene<T : Any>(
    override val key: Any,
    private val backgroundEntry: NavEntry<T>,
    private val overlayEntry: NavEntry<T>,
    override val previousEntries: List<NavEntry<T>>,
) : Scene<T> {
    override val entries: List<NavEntry<T>> = listOf(backgroundEntry, overlayEntry)

    override val content: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .blur(radius = OverlayBackgroundBlurRadius),
            ) {
                backgroundEntry.Content()
            }
            // 오버레이가 소비하지 않은 탭·드래그 등 모든 포인터 이벤트가 뒤 화면으로 통과하지 않게 차단한다.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(key1 = Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                event.changes.forEach { change -> change.consume() }
                            }
                        }
                    },
            )
            overlayEntry.Content()
        }
    }
}

/**
 * [overlay] 메타데이터가 설정된 엔트리를 [OverlayInPaneScene]으로 렌더링하는 [SceneStrategy].
 * 해당 메타데이터가 없는 일반 화면에서는 `null`을 반환해 기본 [androidx.navigation3.scene.SinglePaneSceneStrategy]로 위임한다.
 */
internal class OverlayInPaneSceneStrategy<T : Any> : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(
        entries: List<NavEntry<T>>,
    ): Scene<T>? {
        val overlayEntry = entries.lastOrNull() ?: return null
        val isOverlay = overlayEntry.metadata[OverlayKey] ?: false
        if (!isOverlay) return null

        val previousEntries = entries.dropLast(n = 1)
        val backgroundEntry = previousEntries.lastOrNull() ?: return null

        return OverlayInPaneScene(
            key = overlayEntry.contentKey,
            backgroundEntry = backgroundEntry,
            overlayEntry = overlayEntry,
            previousEntries = previousEntries,
        )
    }

    companion object {
        object OverlayKey : NavMetadataKey<Boolean>

        fun overlay(): Map<String, Any> = metadata {
            put(key = OverlayKey, value = true)
        }
    }
}
