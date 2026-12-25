package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.random.Random

/** 한쪽으로 기우는 각도의 범위. 카드가 앱 아이콘보다 커서 작은 각도로도 흔들림이 보인다. */
private const val MinWiggleDegrees = 0.35f
private const val MaxWiggleDegrees = 0.65f

/** 한쪽 끝에서 반대쪽 끝까지 가는 시간의 범위. */
private val WiggleSwingMillis = 120..150

/**
 * iOS 홈 화면의 편집 모드처럼 좌우로 살짝 흔든다. [enabled]가 꺼지면 제자리로 부드럽게 돌아온다.
 *
 * 기울 때마다 각도와 시간을 새로 골라, 칸끼리 박자가 맞거나 같은 움직임이 되풀이되지 않게 한다.
 * 각도는 그리기 단계에서만 읽어, 흔들리는 동안 다시 구성되지 않는다.
 */
@Composable
internal fun Modifier.archiveWiggle(enabled: Boolean): Modifier {
    val rotation = remember { Animatable(initialValue = 0f) }
    LaunchedEffect(key1 = enabled) {
        if (enabled) {
            val durationScale = coroutineContext[MotionDurationScale]
            var direction = if (Random.nextBoolean()) 1f else -1f
            // 시스템 설정에서 애니메이션을 끄면 흔들지 않고 제자리에 둔다.
            while (durationScale?.scaleFactor != 0f) {
                val degrees = MinWiggleDegrees + Random.nextFloat() * (MaxWiggleDegrees - MinWiggleDegrees)
                rotation.animateTo(
                    targetValue = direction * degrees,
                    animationSpec = tween(
                        durationMillis = WiggleSwingMillis.random(),
                        easing = EaseInOut,
                    ),
                )
                direction = -direction
            }
        }
        rotation.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = ArchiveSelectionFadeMillis),
        )
    }
    return graphicsLayer { rotationZ = rotation.value }
}
