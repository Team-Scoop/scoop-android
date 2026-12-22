package com.hachiware.scoop.feature.intake.impl

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// 어두운 배경은 잠시 유지한 뒤 사라지고, 사용자가 그리기 시작하면 바로 사라진다.
private const val DimHoldMillis = 1500
private const val DimFadeMillis = 500
private const val DismissMillis = 300

// 누르기: 손가락이 나타나면서 눌린 크기까지 작아진다. 작아지는 모습이 보이도록 나타나기는 절반 시간에 끝낸다.
private const val PressMillis = 300
private const val PressStartScale = 1.1f
private const val PressedScale = 0.96f

// 사라지기 전에 손을 떼는 것처럼 조금 커진다. 시작 시각은 안내가 나타난 때부터 잰다.
private const val ReleaseScale = 1f
private const val ReleaseStartMillis = 1000
private const val ReleaseMillis = 250

// 터치 점은 손가락이 눌리면 나타나고, 손을 떼는 동안 사라진다.
private const val DotFadeInMillis = 150

// 누르기가 끝나면 파문이 차례로 퍼지고, 마지막 파문과 함께 손가락이 사라진다.
private const val WaveCount = 2
private const val WaveIntervalMillis = 250
private const val WaveMillis = 1450
private const val RippleMillis = WaveMillis + WaveIntervalMillis * (WaveCount - 1)
private const val FingerFadeOutMillis = 500

private val TouchDotRadius = 16.dp
private val WaveMaxRadius = 48.dp

// 뒤이어 퍼지는 파문은 앞의 것보다 WaveMaxRadius의 이 비율만큼 더 멀리 퍼진다.
private const val WaveGrowthRatio = 0f
private val WaveRingWidth = 2.dp

private val BackdropBlurRadius = 8.dp

// 아이콘에서 화면에 닿는 검지 끝의 위치(viewport 단위). 아이콘 크기를 바꿔도 함께 따라간다.
private const val FingerTouchX = 10f
private const val FingerTouchY = 2f

/**
 * 사진을 고른 직후 선택 방법을 보여 준다. 터치는 가로채지 않는다.
 *
 * @param backdrop 손가락 뒤를 흐리게 비추는 데 쓰는, 아래 화면을 기록한 레이어
 * @param areaBounds 이 화면 좌표의 사진 영역. 안내 문구와 손가락 위치의 기준이다.
 * @param isDismissed 사용자가 그리기 시작해 안내를 바로 닫아야 하는지
 * @param onFinished 안내가 모두 사라진 뒤 호출한다.
 */
@Composable
internal fun SelectionGuide(
    backdrop: GraphicsLayer,
    areaBounds: Rect,
    isDismissed: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimAlpha = remember { Animatable(initialValue = 1f) }
    val fingerAlpha = remember { Animatable(initialValue = 0f) }
    val fingerScale = remember { Animatable(initialValue = PressStartScale) }
    // 누르기가 끝난 뒤 지난 시간(ms).
    val rippleTime = remember { Animatable(initialValue = 0f) }
    val currentOnFinished by rememberUpdatedState(newValue = onFinished)

    LaunchedEffect(key1 = isDismissed) {
        coroutineScope {
            if (isDismissed) {
                val spec = tween<Float>(durationMillis = DismissMillis)
                launch { dimAlpha.animateTo(targetValue = 0f, animationSpec = spec) }
                launch { fingerAlpha.animateTo(targetValue = 0f, animationSpec = spec) }
            } else {
                launch {
                    dimAlpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(
                            durationMillis = DimFadeMillis,
                            delayMillis = DimHoldMillis,
                        ),
                    )
                }
                launch {
                    coroutineScope {
                        launch {
                            fingerAlpha.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(durationMillis = PressMillis / 2),
                            )
                        }
                        launch {
                            fingerScale.animateTo(
                                targetValue = PressedScale,
                                animationSpec = tween(
                                    durationMillis = PressMillis,
                                    easing = EaseInOut,
                                ),
                            )
                        }
                    }
                    launch {
                        rippleTime.animateTo(
                            targetValue = RippleMillis.toFloat(),
                            animationSpec = tween(
                                durationMillis = RippleMillis,
                                easing = LinearEasing,
                            ),
                        )
                    }
                    launch {
                        fingerScale.animateTo(
                            targetValue = ReleaseScale,
                            animationSpec = tween(
                                durationMillis = ReleaseMillis,
                                delayMillis = ReleaseStartMillis - PressMillis,
                                easing = EaseInOut,
                            ),
                        )
                    }
                    fingerAlpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(
                            durationMillis = FingerFadeOutMillis,
                            delayMillis = RippleMillis - FingerFadeOutMillis,
                        ),
                    )
                }
            }
        }
        currentOnFinished()
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = ScoopColors.overlayDim, alpha = dimAlpha.value)
        }
        // 사진 영역의 위치를 알기 전에는 어두운 배경만 그린다.
        if (!areaBounds.isEmpty) {
            Text(
                text = "꾹 눌러 피사체를 선택하세요",
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(x = 0, y = areaBounds.top.roundToInt()) }
                    .padding(top = ScoopSpacing.spacing16)
                    .graphicsLayer { alpha = dimAlpha.value },
                color = ScoopColors.textOnPhoto,
                textAlign = TextAlign.Center,
                style = ScoopTypography.body1Medium,
            )
            GuideFinger(
                backdrop = backdrop,
                areaBounds = areaBounds,
                scale = { fingerScale.value },
                rippleTime = { rippleTime.value },
                dimAlpha = { dimAlpha.value },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = fingerAlpha.value },
            )
        }
    }
}

/** 사진 영역 가운데를 꾹 누르는 손가락과 파문을 그린다. 손가락 뒤는 흐리게 비친다. */
@Composable
private fun GuideFinger(
    backdrop: GraphicsLayer,
    areaBounds: Rect,
    scale: () -> Float,
    rippleTime: () -> Float,
    dimAlpha: () -> Float,
    modifier: Modifier = Modifier,
) {
    val blurred = rememberGraphicsLayer()
    val density = LocalDensity.current.density
    // 첫 path는 손가락 윤곽이다. 블러를 그 모양으로 자르는 데 쓴다.
    val vector = ImageVector.vectorResource(id = R.drawable.ic_guide_finger)
    val painter = rememberVectorPainter(image = vector)
    val icon = remember(key1 = vector, key2 = density) {
        (vector.root.first() as VectorPath).pathData.toPath().apply {
            // XML의 크기가 곧 화면 크기가 되도록 viewport 1단위를 px로 바꾼다.
            val unit = vector.defaultWidth.value * density / vector.viewportWidth
            transform(matrix = Matrix().apply { scale(x = unit, y = unit) })
        }
    }

    Canvas(modifier = modifier) {
        val touch = areaBounds.center
        val tip = Offset(x = FingerTouchX, y = FingerTouchY) *
            (vector.defaultWidth.toPx() / vector.viewportWidth)
        val pressScale = scale()
        // 검지 끝을 누른 자리에 둔 채 아이콘 크기를 바꾼다.
        fun onScreen(iconPoint: Offset) = touch + (iconPoint - tip) * pressScale
        val origin = onScreen(iconPoint = Offset.Zero)
        val shape = Path().apply {
            addPath(path = icon)
            transform(
                matrix = Matrix().apply {
                    translate(x = origin.x, y = origin.y)
                    scale(x = pressScale, y = pressScale)
                },
            )
        }

        // record 블록 안에서 dp를 px로 바꾸면 density가 자신을 참조해 스택이 넘치므로 미리 바꾼다.
        val elapsed = rippleTime()
        val dotRadius = TouchDotRadius.toPx()
        val maxRadius = WaveMaxRadius.toPx()
        val ring = Stroke(width = WaveRingWidth.toPx())

        // 손가락 뒤로 비칠 화면을 흐리게 기록한다. Android 12 미만에서는 흐림 없이 그려진다.
        val blurRadius = BackdropBlurRadius.toPx()
        blurred.renderEffect = BlurEffect(
            radiusX = blurRadius,
            radiusY = blurRadius,
            edgeTreatment = TileMode.Clamp,
        )
        blurred.record {
            drawRect(color = ScoopColors.bgBase)
            drawLayer(graphicsLayer = backdrop)
            drawRect(color = ScoopColors.overlayDim, alpha = dimAlpha())
            drawTouchRipple(
                center = touch,
                elapsed = elapsed,
                dotRadius = dotRadius,
                maxRadius = maxRadius,
                ring = ring,
            )
        }

        drawTouchRipple(
            center = touch,
            elapsed = elapsed,
            dotRadius = dotRadius,
            maxRadius = maxRadius,
            ring = ring,
        )
        clipPath(path = shape) { drawLayer(graphicsLayer = blurred) }
        translate(left = origin.x, top = origin.y) {
            with(receiver = painter) {
                draw(
                    size = Size(
                        width = vector.defaultWidth.toPx() * pressScale,
                        height = vector.defaultHeight.toPx() * pressScale,
                    ),
                )
            }
        }
    }
}

/**
 * 누른 자리의 점과, 바깥으로 퍼지며 옅어지는 파문을 그린다.
 *
 * @param elapsed 누르기가 끝난 뒤 지난 시간(ms). 0이면 아직 누르는 중이라 그리지 않는다.
 */
private fun DrawScope.drawTouchRipple(
    center: Offset,
    elapsed: Float,
    dotRadius: Float,
    maxRadius: Float,
    ring: Stroke,
) {
    if (elapsed <= 0f) return
    val pressed = (elapsed / DotFadeInMillis).coerceIn(minimumValue = 0f, maximumValue = 1f)
    val released = ((elapsed - (ReleaseStartMillis - PressMillis)) / ReleaseMillis)
        .coerceIn(minimumValue = 0f, maximumValue = 1f)
    drawCircle(
        color = Color.White,
        radius = dotRadius,
        center = center,
        alpha = 0.4f * pressed * (1f - released),
    )
    repeat(times = WaveCount) { index ->
        val fraction = (elapsed - index * WaveIntervalMillis) / WaveMillis
        if (fraction <= 0f || fraction >= 1f) return@repeat
        val spread = LinearOutSlowInEasing.transform(fraction = fraction)
        val waveMaxRadius = maxRadius * (1f + WaveGrowthRatio * index)
        val radius = dotRadius + (waveMaxRadius - dotRadius) * spread
        // 시간이 아니라 퍼진 거리에 맞춰, 바깥으로 갈수록 옅어진다.
        val fade = 1f - spread
        drawCircle(color = Color.White, radius = radius, center = center, alpha = 0.15f * fade)
        drawCircle(
            color = Color.White,
            radius = radius,
            center = center,
            alpha = 0.6f * fade,
            style = ring,
        )
    }
}
