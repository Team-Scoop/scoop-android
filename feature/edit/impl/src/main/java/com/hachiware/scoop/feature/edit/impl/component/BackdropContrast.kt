package com.hachiware.scoop.feature.edit.impl.component

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.toSize
import androidx.core.view.WindowCompat
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBackButton
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.feature.edit.impl.export.ImageLuminance
import com.hachiware.scoop.feature.edit.impl.export.PhotoGradient
import kotlin.math.pow

/** 배경 휘도가 이보다 높으면 흰 아이콘의 대비가 3:1보다 낮아지므로 어두운 아이콘으로 바꾼다. */
private const val DarkContentLuminance = 0.3f

/** 배경 휘도가 이보다 낮아져야 흰 아이콘으로 되돌린다. 경계에서 깜빡이지 않도록 [DarkContentLuminance]보다 낮다. */
private const val LightContentLuminance = 0.2f

/** sRGB 색에 곱한 비율을 휘도의 비율로 바꾸는 근사 지수다. */
private const val DisplayGamma = 2.2f

private const val SampleColumns = 12
private const val SampleRows = 4
private const val ContentColorMillis = 200

/** 캔버스에 놓인 사진이나 스티커다. [fitted]는 [StickerTransform.scale]이 1일 때의 크기다. */
internal data class PlacedImage(
    val transform: StickerTransform,
    val fitted: Size,
    val luminance: ImageLuminance,
)

/** 편집 화면에서 [canvas] 안팎에 보이는 배경과 이미지다. */
internal data class Backdrop(
    val canvas: Rect,
    val gradientTop: Float,
    val gradientBottom: Float,
    /** 위에 있는 것이 앞에 온다. */
    val images: List<PlacedImage>,
    /** 캔버스 바깥에 덮은 검정의 불투명도다. */
    val outsideDim: Float,
)

/** [region]에 비치는 평균 상대 휘도다. */
internal fun Backdrop.averageLuminance(region: Rect): Float {
    var sum = 0f
    for (row in 0 until SampleRows) {
        for (column in 0 until SampleColumns) {
            sum += luminanceAt(
                point = Offset(
                    x = region.left + region.width * (column + 0.5f) / SampleColumns,
                    y = region.top + region.height * (row + 0.5f) / SampleRows,
                ),
            )
        }
    }
    return sum / (SampleRows * SampleColumns)
}

private fun Backdrop.luminanceAt(point: Offset): Float {
    val luminance =
        images.firstNotNullOfOrNull { image -> image.luminanceAt(point = point, canvas = canvas) }
            ?: run {
                val fraction = ((point.y - canvas.top) / canvas.height).coerceIn(
                    minimumValue = 0f,
                    maximumValue = 1f
                )
                gradientTop + (gradientBottom - gradientTop) * fraction
            }
    return if (canvas.contains(offset = point)) luminance else luminance * (1f - outsideDim).pow(x = DisplayGamma)
}

/** [point]에 이미지가 없거나 투명하면 null이다. */
private fun PlacedImage.luminanceAt(point: Offset, canvas: Rect): Float? {
    val center = canvas.topLeft + Offset(
        x = transform.centerX * canvas.width,
        y = transform.centerY * canvas.height,
    )
    // 화면의 점을 돌리고 확대하기 전의 이미지 좌표로 되돌린다.
    val fromCenter = point.transformedAround(
        pivot = center,
        zoom = 1f / transform.scale,
        rotationDegrees = -transform.rotationDegrees,
    ) - center
    val x = fromCenter.x / fitted.width + 0.5f
    val y = fromCenter.y / fitted.height + 0.5f
    return if (x in 0f..1f && y in 0f..1f) luminance.at(x = x, y = y) else null
}

/** 휘도가 [luminance]인 배경 위의 아이콘을 어둡게 할지 정한다. 두 기준 사이에서는 [wasDark]를 유지한다. */
internal fun needsDarkContent(luminance: Float, wasDark: Boolean): Boolean =
    luminance > if (wasDark) LightContentLuminance else DarkContentLuminance

/**
 * 상태 바와 뒤로 가기 버튼 뒤에 비치는 밝기를 구하는 데 필요한 배치를 모은다. 모든 좌표는 루트 기준이다.
 * 제스처 도중에도 리컴포지션 없이 바뀌도록 사진과 스티커의 위치는 함수로 받는다.
 */
@Stable
internal class BackdropState(private val overflowState: CanvasOverflowState) {
    var gradient by mutableStateOf<PhotoGradient?>(value = null)
    var photoLuminance by mutableStateOf<ImageLuminance?>(value = null)
    var photo by mutableStateOf<() -> PlacedImage?>(value = { null })

    /** 아래에 있는 스티커가 앞에 온다. */
    var stickerOrder by mutableStateOf<List<Long>>(value = emptyList())
    private val stickers = mutableStateMapOf<Long, () -> PlacedImage?>()
    var canvasBounds by mutableStateOf(value = Rect.Zero)
    var statusBarBounds by mutableStateOf(value = Rect.Zero)
    var backButtonBounds by mutableStateOf(value = Rect.Zero)

    /** 이미지를 읽기 전이거나 삭제한 스티커는 [image]가 null을 반환한다. */
    fun registerSticker(id: Long, image: () -> PlacedImage?) {
        stickers[id] = image
    }

    fun unregisterSticker(id: Long) {
        stickers.remove(key = id)
    }

    /** 아직 놓이지 않았거나 크기가 없으면 null이다. */
    fun luminanceBehind(region: Rect): Float? {
        if (region.isEmpty || canvasBounds.isEmpty) return null
        val gradient = gradient
        return Backdrop(
            canvas = canvasBounds,
            gradientTop = (gradient?.let { Color(color = it.top) }
                ?: ScoopColors.bgBase).luminance(),
            gradientBottom = (gradient?.let { Color(color = it.bottom) }
                ?: ScoopColors.bgBase).luminance(),
            images = stickerOrder.asReversed()
                .mapNotNull { id -> stickers[id]?.invoke() } + listOfNotNull(photo()),
            outsideDim = if (overflowState.isOverflowing) ScoopColors.overlayDimLight.alpha else 0f,
        ).averageLuminance(region = region)
    }
}

internal fun LayoutCoordinates.boundsFromRoot(): Rect =
    Rect(offset = positionInRoot(), size = size.toSize())

/** 상태 바 자리를 재고, 화면에 있는 동안 그 뒤에 비치는 밝기에 맞춰 아이콘 색을 바꾼다. */
@Composable
internal fun StatusBarContrast(state: BackdropState, modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsTopHeight(insets = WindowInsets.statusBars)
            .onGloballyPositioned { coordinates ->
                state.statusBarBounds = coordinates.boundsFromRoot()
            },
    )
    val window = LocalActivity.current?.window ?: return
    LaunchedEffect(key1 = window, key2 = state) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        val hadDarkIcons = controller.isAppearanceLightStatusBars
        var isDark = false
        try {
            snapshotFlow { state.luminanceBehind(region = state.statusBarBounds) }.collect { luminance ->
                if (luminance != null) {
                    isDark = needsDarkContent(luminance = luminance, wasDark = isDark)
                    controller.isAppearanceLightStatusBars = isDark
                }
            }
        } finally {
            controller.isAppearanceLightStatusBars = hadDarkIcons
        }
    }
}

/** 뒤에 비치는 밝기에 맞춰 아이콘 색을 바꾸는 뒤로 가기 버튼이다. */
@Composable
internal fun EditBackButton(
    state: BackdropState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isDark by remember { mutableStateOf(value = false) }
    LaunchedEffect(key1 = state) {
        snapshotFlow { state.luminanceBehind(region = state.backButtonBounds) }.collect { luminance ->
            if (luminance != null) isDark =
                needsDarkContent(luminance = luminance, wasDark = isDark)
        }
    }
    val contentColor = animateColorAsState(
        targetValue = if (isDark) ScoopColors.textOnInverse else ScoopColors.textOnPhoto,
        animationSpec = tween(durationMillis = ContentColorMillis),
        label = "BackButtonColor",
    )
    ScoopBackButton(
        onClick = onClick,
        modifier = modifier.onGloballyPositioned { coordinates ->
            // 터치 영역이 아니라 가운데 절반을 차지하는 아이콘 자리만 본다.
            val bounds = coordinates.boundsFromRoot()
            state.backButtonBounds = bounds.deflate(delta = bounds.width / 4f)
        },
        contentColor = remember { ColorProducer { contentColor.value } },
    )
}
