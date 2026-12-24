package com.hachiware.scoop.feature.edit.impl.canvas

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.feature.edit.impl.component.BottomDimGradient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.roundToInt

private const val DeleteAreaTransitionMillis = 300

private val DeleteIndicatorIconSize = 32.dp
private const val DeleteIndicatorActiveScale = 1.15f

/** 아이콘과 라벨을 합친 높이 정도다. */
private val DeleteCaptureSize = 64.dp
private const val DeleteCaptureMillis = 200

/** 삭제 위치에서 스티커가 아이콘 중심으로부터 손가락 쪽으로 따라가는 비율이다. */
private const val DeleteFollowFraction = 0.15f

private val DeleteTargetPadding = 32.dp

private const val DeleteDimHeightFraction = 0.2f
private val DeleteDimColor = Color.Black.copy(alpha = 0.6f)

internal data class DraggedSticker(
    val id: Long,
    val painter: Painter,
    /** 원래 스티커의 누름 애니메이션을 이어서 그린다. */
    val pressProgress: () -> Float,
    val radiusScale: () -> Float,
)

/** 좌표는 [StickerDeleteArea] 기준 픽셀이다. */
internal data class DraggedStickerPlacement(
    val center: Offset,
    val sidePx: Float,
    val rotationDegrees: Float,
)

/** 제스처 도중에만 쓰는 화면 상태라 ViewModel에 올리지 않는다. */
@Stable
internal class StickerDeleteState(animationScope: CoroutineScope) {
    var draggedSticker by mutableStateOf<DraggedSticker?>(value = null)
        private set

    var placement by mutableStateOf(
        value = DraggedStickerPlacement(center = Offset.Zero, sidePx = 0f, rotationDegrees = 0f),
    )
        private set

    var isOverTarget by mutableStateOf(value = false)
        private set

    var pointer by mutableStateOf(value = Offset.Zero)
        private set

    val isActive: Boolean get() = draggedSticker != null

    val progress = Animatable(initialValue = 0f)

    /** 스티커가 삭제 액션 쪽으로 작아진 정도다. */
    val captureProgress = Animatable(initialValue = 0f)

    /** 삭제 위치에 들어간 때부터 벗어나 원래 크기로 돌아올 때까지 true이며, 이때만 원본 대신 맨 위에 그린다. */
    val isCaptured: Boolean
        get() = isActive && (isOverTarget || captureProgress.value > 0f)

    // 하단 버튼이 사라진 뒤에 삭제 액션이 나타나도록 [progress]를 앞뒤 절반으로 나눠 쓴다.
    val controlsAlpha: Float
        get() = 1f - (progress.value * 2f).coerceIn(minimumValue = 0f, maximumValue = 1f)
    val actionAlpha: Float
        get() = (progress.value * 2f - 1f).coerceIn(minimumValue = 0f, maximumValue = 1f)

    /** 삭제 액션이 대신 놓이는 하단 버튼 영역이다. */
    var actionArea by mutableStateOf(value = Rect.Zero)
        private set

    /** 확대된 인디케이터에서 아이콘의 중심이다. */
    var iconCenter by mutableStateOf(value = Offset.Zero)
        private set

    val alignment = StickerAlignmentState(scope = animationScope)

    // 아래 세 값은 배치 단계에서만 갱신하고 제스처 중에만 읽으므로 관찰하지 않는다.
    private var areaCoordinates: LayoutCoordinates? = null

    private var targetBounds: Rect = Rect.Zero

    private var bottomBarCoordinates: LayoutCoordinates? = null

    private var downPosition = Offset.Zero

    /** 감지기만 읽으므로 관찰하지 않는다. */
    var gesture: StickerGesture? = null
        private set

    fun beginGesture(gesture: StickerGesture): Boolean {
        if (this.gesture != null) return false
        this.gesture = gesture
        return true
    }

    fun endGesture(gesture: StickerGesture, released: Boolean) {
        if (this.gesture !== gesture) return
        this.gesture = null
        gesture.onEnd(released)
    }

    fun cancelGesture(stickerId: Long) {
        val current = gesture?.takeIf { gesture -> gesture.stickerId == stickerId } ?: return
        endGesture(gesture = current, released = false)
    }

    fun onDown(position: Offset) {
        downPosition = position
    }

    /** 마지막으로 손가락이 닿은 위치를 [layer] 기준으로 바꾼다. */
    fun downPositionIn(layer: LayoutCoordinates): Offset? =
        positionIn(layer = layer, position = downPosition)

    /** 제스처로 받은 [position]을 [layer] 기준으로 바꾼다. */
    fun positionIn(layer: LayoutCoordinates, position: Offset): Offset? {
        val area = attachedArea() ?: return null
        if (!layer.isAttached) return null
        return layer.localPositionOf(sourceCoordinates = area, relativeToSource = position)
    }

    fun onAreaPlaced(coordinates: LayoutCoordinates) {
        areaCoordinates = coordinates
    }

    fun onBottomBarPlaced(coordinates: LayoutCoordinates) {
        bottomBarCoordinates = coordinates
    }

    fun onIndicatorPlaced(coordinates: LayoutCoordinates, padding: Float, iconSize: Float) {
        val area = attachedArea() ?: return
        val bounds = area.localBoundingBoxOf(sourceCoordinates = coordinates, clipBounds = false)
        targetBounds = bounds.inflate(delta = padding)
        // 인디케이터는 자기 중심을 기준으로 커지므로, 위쪽에 있는 아이콘의 중심도 함께 밀려난다.
        iconCenter = Offset(
            x = bounds.center.x,
            y = bounds.center.y - (bounds.height - iconSize) / 2 * DeleteIndicatorActiveScale,
        )
    }

    fun startDrag(
        sticker: DraggedSticker,
        layer: LayoutCoordinates,
        transform: StickerTransform,
    ): Boolean {
        if (isActive) return false
        val placement = placementOf(layer = layer, transform = transform) ?: return false
        val area = attachedArea() ?: return false
        // 하단 버튼은 전환 애니메이션 중에 위치가 바뀌므로 끌기를 시작할 때 읽는다.
        bottomBarCoordinates?.takeIf { coordinates -> coordinates.isAttached }?.let { bar ->
            actionArea = area.localBoundingBoxOf(sourceCoordinates = bar, clipBounds = false)
        }
        this.placement = placement
        isOverTarget = false
        draggedSticker = sticker
        return true
    }

    fun move(layer: LayoutCoordinates, transform: StickerTransform) {
        placement = placementOf(layer = layer, transform = transform) ?: return
    }

    fun updateTarget(pointer: Offset): Boolean {
        this.pointer = pointer
        val over = targetBounds.contains(offset = pointer)
        val entered = over && !isOverTarget
        isOverTarget = over
        return entered
    }

    fun drop(id: Long, released: Boolean): Boolean {
        if (draggedSticker?.id != id) return false
        val delete = released && isOverTarget
        release()
        return delete
    }

    private fun attachedArea(): LayoutCoordinates? =
        areaCoordinates?.takeIf { coordinates -> coordinates.isAttached }

    fun placementOf(
        layer: LayoutCoordinates,
        transform: StickerTransform
    ): DraggedStickerPlacement? {
        val area = attachedArea() ?: return null
        if (!layer.isAttached) return null
        return DraggedStickerPlacement(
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

    fun release() {
        draggedSticker = null
        isOverTarget = false
        alignment.end()
    }
}

@Composable
internal fun rememberStickerDeleteState(): StickerDeleteState {
    val animationScope = rememberCoroutineScope()
    val state = remember { StickerDeleteState(animationScope = animationScope) }
    LaunchedEffect(key1 = state) {
        snapshotFlow { state.isActive }.collectLatest { active ->
            state.progress.animateTo(
                targetValue = if (active) 1f else 0f,
                animationSpec = tween(durationMillis = DeleteAreaTransitionMillis),
            )
        }
    }
    LaunchedEffect(key1 = state) {
        snapshotFlow { state.isOverTarget }.collectLatest { over ->
            state.captureProgress.animateTo(
                targetValue = if (over) 1f else 0f,
                animationSpec = tween(durationMillis = DeleteCaptureMillis),
            )
        }
    }
    return state
}

/** 확대된 인디케이터가 가려지지 않도록 인디케이터를 스티커 위에 그린다. */
@Composable
internal fun StickerDeleteArea(
    state: StickerDeleteState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .onPlaced { coordinates -> state.onAreaPlaced(coordinates = coordinates) }
            .recordDownPosition(state = state)
            .stickerTransformGestures(state = state),
    ) {
        content()
        StickerDeleteOverlay(
            state = state,
            modifier = Modifier.matchParentSize(),
        )
    }
}

@Composable
internal fun StickerDeleteDim(
    state: StickerDeleteState,
    modifier: Modifier = Modifier,
) {
    val progress = animateFloatAsState(
        targetValue = if (state.isOverTarget) 1f else 0f,
        animationSpec = tween(durationMillis = DeleteAreaTransitionMillis),
        label = "StickerDeleteDimProgress",
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter,
    ) {
        BottomDimGradient(
            heightFraction = DeleteDimHeightFraction,
            progress = { progress.value },
            color = DeleteDimColor,
        )
    }
}

@Composable
private fun StickerDeleteOverlay(
    state: StickerDeleteState,
    modifier: Modifier = Modifier,
) {
    val visible by remember(key1 = state) { derivedStateOf { state.isActive || state.progress.value > 0f } }
    if (!visible) return

    val density = LocalDensity.current
    val targetPadding = with(receiver = density) { DeleteTargetPadding.toPx() }
    val iconSize = with(receiver = density) { DeleteIndicatorIconSize.toPx() }
    val navigationBarInset = WindowInsets.navigationBars.getBottom(density = density)

    Box(modifier = modifier) {
        val captureProgress = state.captureProgress
        state.draggedSticker?.let { sticker ->
            // 삭제 위치에서는 원래 크기와 상관없이 삭제 액션만 한 크기가 된다. 이미 더 작은 스티커는 키우지 않는다.
            val capturedSidePx = with(receiver = density) { DeleteCaptureSize.toPx() }
            val displayedSidePx = {
                val side = state.placement.sidePx
                side + (minOf(a = side, b = capturedSidePx) - side) * captureProgress.value
            }
            Box(
                modifier = Modifier
                    .stickerPlacement(
                        side = { displayedSidePx() },
                        center = {
                            lerp(
                                start = state.placement.center + state.alignment.visualOffset,
                                stop = state.iconCenter +
                                        (state.pointer - state.iconCenter) * DeleteFollowFraction,
                                fraction = captureProgress.value,
                            )
                        },
                    )
                    .graphicsLayer {
                        rotationZ = state.placement.rotationDegrees
                        // 원본과 같은 프레임에 맞바뀌도록 미리 배치해 두고 그리기 단계에서만 드러낸다.
                        alpha = if (state.isCaptured) 1f else 0f
                    },
            ) {
                Image(
                    painter = sticker.painter,
                    contentDescription = "옮기는 스티커",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(all = StickerFrameInset),
                )
                StickerSelectionFrame(
                    onDuplicateClick = {},
                    pressProgress = sticker.pressProgress,
                    radiusScale = { sticker.radiusScale() * displayedSidePx() / state.placement.sidePx },
                    decorationAlpha = { 1f - captureProgress.value },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        StickerDeleteIndicator(
            active = state.isOverTarget,
            modifier = Modifier
                .align(alignment = Alignment.TopCenter)
                // 하단 버튼이 있던 영역의 가운데에 두되, 내비게이션 바와는 겹치지 않게 한다.
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints = constraints)
                    val area = state.actionArea
                    val top = minOf(
                        a = area.center.y - placeable.height / 2f,
                        b = area.bottom - navigationBarInset - placeable.height,
                    )
                    layout(width = placeable.width, height = placeable.height) {
                        placeable.place(x = 0, y = top.roundToInt())
                    }
                }
                .graphicsLayer { alpha = state.actionAlpha }
                .onPlaced { coordinates ->
                    state.onIndicatorPlaced(
                        coordinates = coordinates,
                        padding = targetPadding,
                        iconSize = iconSize,
                    )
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

@Preview(name = "StickerDeleteIndicator", showBackground = true, backgroundColor = 0xFF090A0C)
@Composable
private fun StickerDeleteIndicatorPreview() {
    StickerDeleteIndicator(
        active = false,
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
    )
}
