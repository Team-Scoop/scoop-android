package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.hachiware.scoop.domain.edit.model.EditDocument
import com.hachiware.scoop.domain.edit.model.StickerTransform
import kotlin.math.roundToInt

/** 스티커 id는 0부터 시작하므로 겹치지 않는다. */
private const val PhotoGestureId = -1L

/** 확대해도 흐려지지 않도록 화면 크기가 아니라 이 크기로 읽는다. */
private const val PhotoDecodeSide = 2560

/** 사진보다 넓은 곳에서 받은 터치를 [EditPhoto]에 넘기는 창구다. */
internal class PhotoGestureTarget {
    var beginGesture: (pointerId: PointerId) -> Unit = {}
}

/**
 * 스티커나 버튼이 받지 않은 터치를 사진 제스처로 넘긴다. 사진 위든 바깥의 빈 곳이든 똑같이 동작한다.
 * 누른 뒤의 이동·확대·회전은 [stickerTransformGestures]가 처리한다.
 */
internal fun Modifier.photoGestures(target: PhotoGestureTarget, deleteState: StickerDeleteState): Modifier =
    pointerInput(key1 = target, key2 = deleteState) {
        try {
            awaitEachGesture {
                val down = awaitFirstDown()
                down.consume()
                target.beginGesture(down.id)
            }
        } finally {
            // 단계 전환 등으로 입력이 취소되어도 그때까지의 변화를 커밋한다.
            deleteState.cancelGesture(stickerId = PhotoGestureId)
        }
    }

/**
 * 스티커와 같은 제스처로 옮기는 사진이다. 선택 테두리·조작 핸들·위치 정렬·삭제는 없다.
 * 스티커와 달리 두 손가락의 가운데를 기준으로 확대·회전한다. 터치는 [photoGestures]로 받는다.
 * 겹친 스티커를 차례로 고를 때도 대상이 되지 않는다.
 * 제스처 도중에는 리컴포지션 없이 배치·그리기 단계에서만 위치를 읽는다.
 */
@Composable
internal fun EditPhoto(
    imageUri: String,
    transform: StickerTransform,
    gestureTarget: PhotoGestureTarget,
    callbacks: StickerLayerCallbacks,
    deleteState: StickerDeleteState,
    overflowState: CanvasOverflowState,
    backdropState: BackdropState,
    layerCoordinates: LayoutCoordinatesHolder,
    movableArea: () -> LayoutCoordinates?,
    modifier: Modifier = Modifier,
) {
    val committedTransform by rememberUpdatedState(newValue = transform)
    val currentCallbacks by rememberUpdatedState(newValue = callbacks)
    val currentMovableArea by rememberUpdatedState(newValue = movableArea)
    val hapticFeedback = LocalHapticFeedback.current
    val rotationSnap = rememberRotationSnapState()
    val density = LocalDensity.current
    val context = LocalContext.current
    val request = remember(key1 = context, key2 = imageUri) {
        ImageRequest.Builder(context = context).data(data = imageUri).size(size = PhotoDecodeSide).build()
    }
    var aspectRatio by remember(key1 = imageUri) { mutableStateOf<Float?>(value = null) }
    var liveTransform by remember { mutableStateOf<StickerTransform?>(value = null) }
    val current = remember { { liveTransform ?: committedTransform } }
    // [RotationSnapState.visualOffset]만큼 돌려 그릴 때의 기준점이며, 캔버스 기준 픽셀이다.
    var rotationPivot by remember { mutableStateOf(value = Offset.Zero) }

    LaunchedEffect(key1 = transform) { liveTransform = null }

    // 비율을 알기 전에는 캔버스 전체에 놓는다. 그림은 그 안에 맞춰 그려지므로 알고 난 뒤와 같아 보인다.
    fun fittedSize(width: Int, height: Int): Size = fittedPhotoSize(
        aspectRatio = aspectRatio ?: (width.toFloat() / height),
        canvasWidth = width.toFloat(),
        canvasHeight = height.toFloat(),
    )

    val isOverflowing by remember(key1 = imageUri, key2 = density, key3 = overflowState) {
        derivedStateOf {
            val canvasSize = overflowState.canvasSize
            aspectRatio != null && canvasSize != IntSize.Zero && current().photoOverflows(
                fitted = fittedSize(width = canvasSize.width, height = canvasSize.height),
                area = canvasSize,
                tolerancePx = with(receiver = density) { StickerOverflowTolerance.toPx() },
            )
        }
    }
    DisposableEffect(key1 = imageUri, key2 = overflowState, key3 = density) {
        overflowState.register(id = PhotoGestureId, isOverflowing = { isOverflowing })
        onDispose { overflowState.unregister(id = PhotoGestureId) }
    }
    DisposableEffect(key1 = imageUri, key2 = backdropState) {
        backdropState.photo = {
            val luminance = backdropState.photoLuminance
            val canvasSize = overflowState.canvasSize
            if (luminance == null || aspectRatio == null || canvasSize == IntSize.Zero) {
                null
            } else {
                PlacedImage(
                    transform = current(),
                    fitted = fittedSize(width = canvasSize.width, height = canvasSize.height),
                    luminance = luminance,
                )
            }
        }
        onDispose { backdropState.photo = { null } }
    }

    fun updateLive(pan: Offset, zoom: Float, rotation: Float, pivot: Offset?) {
        val layer = layerCoordinates.value ?: return
        val canvasSize = layer.size
        if (aspectRatio == null || canvasSize.width == 0 || canvasSize.height == 0) return
        val placed = current()
        val center = Offset(x = placed.centerX * canvasSize.width, y = placed.centerY * canvasSize.height)
        // 배율이 한계에 닿으면 더 커지지 않은 만큼은 중심도 옮기지 않는다.
        val appliedZoom = (placed.scale * zoom).coerceIn(range = EditDocument.PhotoScaleRange) / placed.scale
        val layerPivot = pivot?.let { position -> deleteState.positionIn(layer = layer, position = position) }
            ?: center
        val rotated = rotationSnap.rotate(delta = rotation)
        if (rotated.released != 0f) rotationPivot = layerPivot + pan
        if (rotated.snapped) {
            hapticFeedback.performHapticFeedback(hapticFeedbackType = HapticFeedbackType.TextHandleMove)
        }
        val shift = center.transformedAround(
            pivot = layerPivot,
            zoom = appliedZoom,
            rotationDegrees = rotated.delta,
        ) - center
        liveTransform = placed.transformed(
            panX = (pan.x + shift.x) / canvasSize.width,
            panY = (pan.y + shift.y) / canvasSize.height,
            zoom = zoom,
            rotationDelta = rotated.delta,
            scaleRange = EditDocument.PhotoScaleRange,
        ).photoKeptInMovableArea(
            fitted = fittedSize(width = canvasSize.width, height = canvasSize.height),
            layer = layer,
            area = currentMovableArea(),
        )
    }

    fun endGesture() {
        liveTransform?.let { live -> currentCallbacks.onPhotoTransformCommit(live) }
    }

    fun beginGesture(pointerId: PointerId) {
        val claimed = deleteState.beginGesture(
            gesture = StickerGesture(
                stickerId = PhotoGestureId,
                pointerId = pointerId,
                resizeCenter = null,
                onTap = null,
                onTransform = ::updateLive,
                // 위치 정렬과 삭제가 없으므로 끌기를 따로 다루지 않고, 이후의 이동도 onTransform으로 받는다.
                onDragStart = { overSlop, _, _ ->
                    updateLive(pan = overSlop, zoom = 1f, rotation = 0f, pivot = null)
                    false
                },
                onDrag = { _, _, _ -> },
                onDragCancel = {},
                onEnd = { endGesture() },
            ),
        )
        if (claimed) {
            rotationSnap.start(rotationDegrees = current().rotationDegrees)
            // 다른 스티커를 잡았을 때처럼 누르는 순간 선택을 푼다.
            currentCallbacks.onCanvasTap()
        }
    }

    SideEffect { gestureTarget.beginGesture = ::beginGesture }

    AsyncImage(
        model = request,
        contentDescription = "편집 중인 사진",
        modifier = modifier
            // 스티커를 끄는 동안에는 캔버스가 자르지 않으므로 여기서 대신 자른다.
            .clipToCanvas(
                bounds = { deleteState.alignment.canvasBounds.takeIf { deleteState.isActive } },
            )
            .layout { measurable, constraints ->
                val width = constraints.maxWidth
                val height = constraints.maxHeight
                val fitted = fittedSize(width = width, height = height)
                val placeable = measurable.measure(
                    constraints = Constraints.fixed(
                        width = fitted.width.roundToInt(),
                        height = fitted.height.roundToInt(),
                    ),
                )
                layout(width = width, height = height) {
                    val placed = current()
                    val center = Offset(x = placed.centerX * width, y = placed.centerY * height)
                        .transformedAround(
                            pivot = rotationPivot,
                            zoom = 1f,
                            rotationDegrees = rotationSnap.visualOffset,
                        )
                    placeable.place(
                        x = (center.x - placeable.width / 2f).roundToInt(),
                        y = (center.y - placeable.height / 2f).roundToInt(),
                    )
                }
            }
            .graphicsLayer {
                val placed = current()
                scaleX = placed.scale
                scaleY = placed.scale
                rotationZ = placed.rotationDegrees + rotationSnap.visualOffset
            },
        contentScale = ContentScale.Fit,
        onSuccess = { state ->
            val size = state.painter.intrinsicSize
            if (size.isSpecified && size.width > 0f && size.height > 0f) {
                aspectRatio = size.width / size.height
            }
        },
    )
}
