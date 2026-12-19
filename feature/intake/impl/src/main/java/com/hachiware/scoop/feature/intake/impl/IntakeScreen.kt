package com.hachiware.scoop.feature.intake.impl

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopPrimaryActionButton
import com.hachiware.scoop.core.designsystem.component.ScoopTopBar
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import com.hachiware.scoop.feature.intake.impl.contract.IntakeError
import com.hachiware.scoop.feature.intake.impl.contract.IntakeEvent
import com.hachiware.scoop.feature.intake.impl.contract.IntakeUiState

private val ObjectThumbnailSize = 96.dp
private val LassoWidth = 3.dp
private val LassoDash = 8.dp

// 이보다 좁게 그린 올가미는 실수로 보고 무시한다(이미지 크기에 대한 비율).
private const val MinLassoSpan = 0.03f

/** 내 스티커 가져오기 화면을 그린다. */
@Composable
internal fun IntakeScreen(
    uiState: IntakeUiState,
    sendEvent: (IntakeEvent) -> Unit,
    onPickImageClick: () -> Unit,
) {
    BackHandler { sendEvent(IntakeEvent.BackClicked) }

    Scaffold(
        topBar = {
            ScoopTopBar(
                title = {
                    Text(
                        text = "내 스티커 가져오기",
                        color = ScoopColors.textPrimary,
                        style = ScoopTypography.heading2,
                    )
                },
                actions = {
                    if (uiState.image != null) {
                        TopBarTextButton(
                            text = "다른 사진",
                            enabled = !uiState.isBusy,
                            onClick = onPickImageClick,
                        )
                    }
                },
            )
        },
        containerColor = ScoopColors.bgBase,
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(paddingValues = innerPadding)
        val image = uiState.image
        if (image == null) {
            EmptyContent(
                uiState = uiState,
                onPickImageClick = onPickImageClick,
                modifier = contentModifier,
            )
        } else {
            ImageContent(
                image = image,
                uiState = uiState,
                onLassoDrawn = { points -> sendEvent(IntakeEvent.LassoDrawn(points = points)) },
                modifier = contentModifier,
            )
        }
    }
}

/** 아직 사진을 고르지 않았을 때 선택 버튼을 보여 준다. */
@Composable
private fun EmptyContent(
    uiState: IntakeUiState,
    onPickImageClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = ScoopLayout.screenPadding),
        verticalArrangement = Arrangement.spacedBy(
            space = ScoopSpacing.spacing12,
            alignment = Alignment.CenterVertically,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (uiState.isLoadingImage) {
            CircularProgressIndicator(color = ScoopColors.brandDefault)
        } else {
            if (uiState.error != null) {
                StatusText(text = uiState.error.message())
            }
            ScoopPrimaryActionButton(text = "사진 선택", onClick = onPickImageClick)
        }
    }
}

/** 고른 사진을 크게 보여 주고, 아래에 추출한 객체를 나열한다. */
@Composable
private fun ImageContent(
    image: Bitmap,
    uiState: IntakeUiState,
    onLassoDrawn: (List<ImagePoint>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val imageBitmap = remember(key1 = image) { image.asImageBitmap() }
    val currentOnLassoDrawn by rememberUpdatedState(newValue = onLassoDrawn)
    // 손을 떼기 전까지 그리고 있는 올가미다.
    var drawing by remember(key1 = image) {
        mutableStateOf(value = emptyList<ImagePoint>())
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing12),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .weight(weight = 1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            // 영역의 비율을 사진과 맞춰, 그린 위치를 그대로 사진 좌표 비율로 바꾼다.
            Box(
                modifier = Modifier
                    .aspectRatio(ratio = image.width.toFloat() / image.height)
                    .pointerInput(key1 = image) {
                        detectLasso(
                            onDraw = { drawing = it },
                            onComplete = { currentOnLassoDrawn(it) },
                        )
                    },
            ) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "선택한 사진",
                    modifier = Modifier.fillMaxSize(),
                )
                val lasso = uiState.extractingLasso ?: drawing
                if (lasso.isNotEmpty()) {
                    LassoOutline(points = lasso, modifier = Modifier.fillMaxSize())
                }
            }
        }
        StatusText(
            text = when {
                uiState.isLoadingImage -> "사진을 불러오고 있어요"
                uiState.extractingLasso != null -> "객체를 추출하고 있어요"
                uiState.error != null -> uiState.error.message()
                else -> "가져올 객체를 둘러 그려 주세요"
            },
        )
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .height(height = ObjectThumbnailSize),
            contentPadding = PaddingValues(horizontal = ScoopLayout.screenPadding),
            horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
        ) {
            items(items = uiState.objects) { extracted ->
                ObjectThumbnail(extracted = extracted)
            }
        }
    }
}

private fun PointerInputScope.toImagePoint(offset: Offset): ImagePoint = ImagePoint(
    x = (offset.x / size.width).coerceIn(minimumValue = 0f, maximumValue = 1f),
    y = (offset.y / size.height).coerceIn(minimumValue = 0f, maximumValue = 1f),
)

/**
 * 드래그한 경로를 올가미로 모은다.
 *
 * @param onDraw 그리는 동안의 경로. 손을 떼거나 취소하면 빈 목록을 전달한다.
 * @param onComplete 손을 뗐을 때 충분히 넓게 그린 경로
 */
private suspend fun PointerInputScope.detectLasso(
    onDraw: (List<ImagePoint>) -> Unit,
    onComplete: (List<ImagePoint>) -> Unit,
) {
    val points = mutableListOf<ImagePoint>()

    fun finish(isCancelled: Boolean) {
        val isWideEnough = points.size >= 3 &&
            points.maxOf { it.x } - points.minOf { it.x } >= MinLassoSpan &&
            points.maxOf { it.y } - points.minOf { it.y } >= MinLassoSpan
        if (!isCancelled && isWideEnough) onComplete(points.toList())
        points.clear()
        onDraw(emptyList())
    }

    detectDragGestures(
        onDragStart = { offset ->
            points.clear()
            points.add(element = toImagePoint(offset = offset))
        },
        onDrag = { change, _ ->
            change.consume()
            points.add(element = toImagePoint(offset = change.position))
            onDraw(points.toList())
        },
        onDragEnd = { finish(isCancelled = false) },
        onDragCancel = { finish(isCancelled = true) },
    )
}

/** 그린 경로는 실선으로, 끝점에서 시작점으로 닫는 직선은 점선으로 그린다. */
@Composable
private fun LassoOutline(
    points: List<ImagePoint>,
    modifier: Modifier = Modifier,
) {
    val color = ScoopColors.brandDefault

    Canvas(modifier = modifier) {
        val offsets = points.map { Offset(x = it.x * size.width, y = it.y * size.height) }
        val path = Path()
        path.moveTo(x = offsets.first().x, y = offsets.first().y)
        offsets.drop(n = 1).forEach { path.lineTo(x = it.x, y = it.y) }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = LassoWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawLine(
            color = color,
            start = offsets.last(),
            end = offsets.first(),
            strokeWidth = LassoWidth.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                intervals = floatArrayOf(LassoDash.toPx(), LassoDash.toPx()),
            ),
        )
    }
}

@Composable
private fun ObjectThumbnail(extracted: Bitmap) {
    val imageBitmap = remember(key1 = extracted) { extracted.asImageBitmap() }

    Image(
        bitmap = imageBitmap,
        contentDescription = "추출한 객체",
        modifier = Modifier
            .size(size = ObjectThumbnailSize)
            .clip(shape = ScoopShapes.card)
            .background(color = ScoopColors.bgFill)
            .padding(all = ScoopSpacing.spacing8),
    )
}

@Composable
private fun TopBarTextButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(
            contentColor = ScoopColors.brandDefault,
            disabledContentColor = ScoopColors.textDisabled,
        ),
    ) {
        Text(text = text, style = ScoopTypography.label1Medium)
    }
}

@Composable
private fun StatusText(text: String) {
    Text(
        text = text,
        color = ScoopColors.textSecondary,
        style = ScoopTypography.body1Regular,
    )
}

private fun IntakeError.message(): String = when (this) {
    IntakeError.ImageLoadFailed -> "사진을 불러오지 못했어요"
    IntakeError.ObjectNotFound -> "객체를 찾지 못했어요. 다시 둘러 주세요"
    IntakeError.ExtractionFailed -> "객체를 추출하지 못했어요"
}

@Preview(name = "IntakeScreen")
@Composable
private fun IntakeScreenPreview() {
    IntakeScreen(uiState = IntakeUiState(), sendEvent = {}, onPickImageClick = {})
}
