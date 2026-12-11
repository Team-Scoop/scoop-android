package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopStickerFrameInset
import com.hachiware.scoop.core.designsystem.component.ScoopStickerSelectionFrame
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R
import com.hachiware.scoop.domain.edit.model.StickerTransform
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs

private const val DeleteAreaTransitionMillis = 300

private const val DeleteAreaHeightFraction = 0.35f

private val DeleteIndicatorIconSize = 40.dp
private const val DeleteIndicatorActiveScale = 1.25f

private val DeleteTargetPadding = 32.dp

internal data class HeldSticker(val id: Long, val stickerKey: String)

/** 좌표는 [StickerDeleteArea] 기준 픽셀이다. */
internal data class HeldStickerPlacement(
    val center: Offset,
    val sidePx: Float,
    val rotationDegrees: Float,
)

/** 제스처 도중에만 쓰는 화면 상태라 ViewModel에 올리지 않는다. */
@Stable
internal class StickerDeleteState {
    var heldSticker by mutableStateOf<HeldSticker?>(value = null)
        private set

    var placement by mutableStateOf(
        value = HeldStickerPlacement(center = Offset.Zero, sidePx = 0f, rotationDegrees = 0f),
    )
        private set

    var isOverTarget by mutableStateOf(value = false)
        private set

    val isActive: Boolean get() = heldSticker != null

    val progress = Animatable(initialValue = 0f)

    // 아래 두 값은 배치 단계에서만 갱신하고 제스처 중에만 읽으므로 관찰하지 않는다.
    private var areaCoordinates: LayoutCoordinates? = null

    private var targetBounds: Rect = Rect.Zero

    /** 원본 스티커는 이 범위 밖에서 잘려 있어 입력을 받지 못한다. */
    private var touchableBounds: Rect = Rect.Zero

    fun onAreaPlaced(coordinates: LayoutCoordinates) {
        areaCoordinates = coordinates
    }

    fun onIndicatorPlaced(coordinates: LayoutCoordinates, padding: Float) {
        val area = attachedArea() ?: return
        targetBounds = area
            .localBoundingBoxOf(sourceCoordinates = coordinates, clipBounds = false)
            .inflate(delta = padding)
    }

    fun toAreaPosition(source: LayoutCoordinates, position: Offset): Offset? {
        val area = attachedArea() ?: return null
        if (!source.isAttached) return null
        return area.localPositionOf(sourceCoordinates = source, relativeToSource = position)
    }

    fun hold(
        sticker: HeldSticker,
        layer: LayoutCoordinates,
        transform: StickerTransform,
        movableArea: LayoutCoordinates,
    ): Boolean {
        if (isActive) return false
        val area = attachedArea() ?: return false
        if (!movableArea.isAttached) return false
        val placement = placementOf(layer = layer, transform = transform) ?: return false
        this.placement = placement
        touchableBounds =
            area.localBoundingBoxOf(sourceCoordinates = movableArea, clipBounds = false)
        isOverTarget = false
        heldSticker = sticker
        return true
    }

    fun move(layer: LayoutCoordinates, transform: StickerTransform, pointer: Offset): Boolean {
        placement = placementOf(layer = layer, transform = transform) ?: return false
        val over = targetBounds.contains(offset = pointer)
        val entered = over && !isOverTarget
        isOverTarget = over
        return entered
    }

    fun drop(id: Long, released: Boolean): Boolean {
        if (heldSticker?.id != id) return false
        val delete = released && isOverTarget
        release()
        return delete
    }

    private fun attachedArea(): LayoutCoordinates? =
        areaCoordinates?.takeIf { coordinates -> coordinates.isAttached }

    private fun placementOf(
        layer: LayoutCoordinates,
        transform: StickerTransform
    ): HeldStickerPlacement? {
        val area = attachedArea() ?: return null
        if (!layer.isAttached) return null
        return HeldStickerPlacement(
            center = area.localPositionOf(
                sourceCoordinates = layer,
                relativeToSource = Offset(
                    x = transform.centerX * layer.size.width,
                    y = transform.centerY * layer.size.height,
                ),
            ),
            sidePx = transform.scale * layer.size.width,
            rotationDegrees = transform.rotationDegrees,
        )
    }

    fun isOnHeldSticker(position: Offset, frameInset: Float): Boolean {
        if (!touchableBounds.contains(offset = position)) return false
        val local = (position - placement.center).rotate(degrees = -placement.rotationDegrees)
        val halfSide = placement.sidePx / 2f + frameInset
        return abs(x = local.x) <= halfSide && abs(x = local.y) <= halfSide
    }

    fun release() {
        heldSticker = null
        isOverTarget = false
    }
}

@Composable
internal fun rememberStickerDeleteState(): StickerDeleteState {
    val state = remember { StickerDeleteState() }
    LaunchedEffect(key1 = state) {
        snapshotFlow { state.isActive }.collectLatest { active ->
            state.progress.animateTo(
                targetValue = if (active) 1f else 0f,
                animationSpec = tween(durationMillis = DeleteAreaTransitionMillis),
            )
        }
    }
    return state
}

/**
 * 확대된 인디케이터가 가려지지 않도록 인디케이터를 스티커 위에 그린다.
 * 흐림은 Android 13(API 33) 이상에서만 적용된다.
 */
@Composable
internal fun StickerDeleteArea(
    state: StickerDeleteState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .onPlaced { coordinates -> state.onAreaPlaced(coordinates = coordinates) }
            .blockOtherPointers(state = state),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .bottomGradientBlur(heightFraction = DeleteAreaHeightFraction) { state.progress.value },
        ) {
            content()
        }
        StickerDeleteOverlay(
            state = state,
            modifier = Modifier.matchParentSize(),
        )
    }
}

/** 확대·회전으로 넘어갈 수 있도록 들고 있는 스티커 위에 닿은 손가락만 통과시킨다. */
private fun Modifier.blockOtherPointers(state: StickerDeleteState): Modifier =
    pointerInput(key1 = state) {
        val blocked = mutableSetOf<PointerId>()
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent(pass = PointerEventPass.Initial).changes.forEach { change ->
                    if (change.changedToDown() && state.isActive &&
                        !state.isOnHeldSticker(
                            position = change.position,
                            frameInset = ScoopStickerFrameInset.toPx()
                        )
                    ) {
                        blocked.add(change.id)
                    }
                    val isBlocked = change.id in blocked
                    if (!change.pressed) blocked.remove(change.id)
                    if (isBlocked) change.consume()
                }
            }
        }
    }

@Composable
private fun StickerDeleteOverlay(
    state: StickerDeleteState,
    modifier: Modifier = Modifier,
) {
    val visible by remember(state) { derivedStateOf { state.isActive || state.progress.value > 0f } }
    if (!visible) return

    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val targetPadding = with(LocalDensity.current) { DeleteTargetPadding.toPx() }

    Box(modifier = modifier) {
        BottomDimGradient(
            heightFraction = DeleteAreaHeightFraction,
            progress = { state.progress.value },
            modifier = Modifier.align(alignment = Alignment.BottomCenter),
        )
        state.heldSticker?.let { sticker ->
            ScoopStickerSelectionFrame(
                selected = true,
                handlesVisible = false,
                onDuplicateClick = {},
                modifier = Modifier
                    .stickerPlacement(
                        side = { state.placement.sidePx },
                        center = { state.placement.center },
                    )
                    .graphicsLayer { rotationZ = state.placement.rotationDegrees },
            ) {
                Image(
                    painter = painterResource(id = stickerDrawableRes(stickerKey = sticker.stickerKey)),
                    contentDescription = "옮기는 스티커",
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        StickerDeleteIndicator(
            active = state.isOverTarget,
            modifier = Modifier
                .align(alignment = Alignment.BottomCenter)
                .padding(bottom = maxOf(navigationBarInset, ScoopSpacing.spacing40))
                .graphicsLayer { alpha = state.progress.value }
                .onPlaced { coordinates ->
                    state.onIndicatorPlaced(coordinates = coordinates, padding = targetPadding)
                },
        )
    }
}

@Composable
private fun StickerDeleteIndicator(
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val scale = animateFloatAsState(
        targetValue = if (active) DeleteIndicatorActiveScale else 1f,
        label = "StickerDeleteIndicatorScale",
    )

    Column(
        modifier = modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        },
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_trash),
            contentDescription = null,
            modifier = Modifier.size(size = DeleteIndicatorIconSize),
            tint = ScoopColors.textOnPhoto,
        )
        Text(
            text = "삭제하기",
            color = ScoopColors.textOnPhoto,
            style = ScoopTypography.body1Medium,
        )
    }
}

@Preview(name = "StickerDeleteIndicator", showBackground = true, backgroundColor = 0xFF111111)
@Composable
private fun StickerDeleteIndicatorPreview() {
    StickerDeleteIndicator(
        active = false,
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
    )
}
