package com.hachiware.scoop.feature.intake.impl

import android.graphics.Bitmap
import android.graphics.Paint
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBackButton
import com.hachiware.scoop.core.designsystem.component.ScoopPrimaryActionButton
import com.hachiware.scoop.core.designsystem.effect.ScoopBlur
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.ui.transition.myStickerSharedKey
import com.hachiware.scoop.core.ui.transition.navSharedBounds
import com.hachiware.scoop.feature.intake.impl.component.DetailActionBar
import com.hachiware.scoop.feature.intake.impl.contract.Cutout
import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import com.hachiware.scoop.feature.intake.impl.contract.IntakeError
import com.hachiware.scoop.feature.intake.impl.contract.IntakeEvent
import com.hachiware.scoop.feature.intake.impl.contract.IntakeUiState
import com.hachiware.scoop.feature.intake.impl.contract.Prompt
import com.hachiware.scoop.feature.intake.impl.segmentation.dragPromptOf
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import com.hachiware.scoop.core.resource.R as ResourceR

private val TopBarHeight = 56.dp
private val TopBarButtonSize = 48.dp
private val LassoWidth = 3.dp
private val LassoShadowRadius = 4.dp
private val LassoShadowColor = Color.Black.copy(alpha = 0.35f)
private const val MorphDurationMillis = 600

private const val BlurDurationMillis = 500
private const val EffectCycleMillis = 2800

// 이보다 좁게 끈 것은 탭하다 손가락이 밀린 것으로 본다(이미지 크기에 대한 비율).
private const val MinDragSpan = 0.03f

@Composable
internal fun IntakeScreen(
    uiState: IntakeUiState,
    sendEvent: (IntakeEvent) -> Unit,
    onPickImageClick: () -> Unit,
) {
    BackHandler { sendEvent(IntakeEvent.BackClicked) }

    val backdrop = rememberGraphicsLayer()
    var screenOrigin by remember { mutableStateOf(value = Offset.Zero) }
    var imageAreaBounds by remember { mutableStateOf(value = Rect.Zero) }
    var isSelectionStarted by remember(key1 = uiState.image) { mutableStateOf(value = false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { screenOrigin = it.positionInRoot() },
    ) {
        Scaffold(
            modifier = Modifier.drawWithContent {
                if (uiState.isGuideVisible) {
                    backdrop.record { this@drawWithContent.drawContent() }
                    drawLayer(graphicsLayer = backdrop)
                } else {
                    drawContent()
                }
            },
            topBar = {
                IntakeTopBar(
                    onBackClick = { sendEvent(IntakeEvent.BackClicked) },
                    onCloseClick = { sendEvent(IntakeEvent.BackClicked) },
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
                    onPromptGiven = { sendEvent(IntakeEvent.PromptGiven(prompt = it)) },
                    onSelectionStart = { isSelectionStarted = true },
                    onImageAreaPlaced = { imageAreaBounds = it },
                    onResetClick = { sendEvent(IntakeEvent.ResetClicked) },
                    onSaveClick = { sendEvent(IntakeEvent.SaveClicked) },
                    modifier = contentModifier,
                )
            }
        }
        if (uiState.isGuideVisible) {
            // 새 사진마다 안내를 처음부터 보여 준다.
            key(uiState.image) {
                SelectionGuide(
                    backdrop = backdrop,
                    areaBounds = imageAreaBounds.translate(offset = -screenOrigin),
                    isDismissed = isSelectionStarted,
                    onFinished = { sendEvent(IntakeEvent.GuideFinished) },
                )
            }
        }
    }
}

@Composable
private fun IntakeTopBar(
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(height = TopBarHeight)
            .padding(horizontal = ScoopSpacing.spacing8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        ScoopBackButton(onClick = onBackClick)
        Box(
            modifier = Modifier
                .size(size = TopBarButtonSize)
                .clickable(
                    interactionSource = null,
                    indication = null,
                    role = Role.Button,
                    onClick = onCloseClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = ResourceR.drawable.ic_close),
                contentDescription = "닫기",
                modifier = Modifier.size(size = ScoopIconSize.size24),
                tint = ScoopColors.textOnPhoto,
            )
        }
    }
}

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

@Composable
private fun ImageContent(
    image: Bitmap,
    uiState: IntakeUiState,
    onPromptGiven: (Prompt) -> Unit,
    onSelectionStart: () -> Unit,
    onImageAreaPlaced: (Rect) -> Unit,
    onResetClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val imageBitmap = remember(key1 = image) { image.asImageBitmap() }
    val currentOnPromptGiven by rememberUpdatedState(newValue = onPromptGiven)
    val currentOnSelectionStart by rememberUpdatedState(newValue = onSelectionStart)
    var drawing by remember(key1 = image) {
        mutableStateOf(value = emptyList<ImagePoint>())
    }
    val selection = uiState.selection
    val canSelect = selection == null && uiState.extractingPrompt == null
    val cutoutBitmap = remember(key1 = selection) { selection?.cutout?.bitmap?.asImageBitmap() }
    val morphs = remember(key1 = image, key2 = selection) {
        selection?.let {
            lassoMorphs(
                prompt = it.prompt,
                contours = it.contours,
                imageWidth = image.width,
                imageHeight = image.height,
            )
        }.orEmpty()
    }
    val morphProgress = remember(key1 = selection) { Animatable(initialValue = 0f) }
    val blurProgress = remember(key1 = selection) { Animatable(initialValue = 0f) }
    val effectCycle = remember(key1 = selection) { Animatable(initialValue = 0f) }
    LaunchedEffect(key1 = selection) {
        if (selection == null) return@LaunchedEffect
        morphProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = MorphDurationMillis,
                easing = FastOutSlowInEasing,
            ),
        )
        launch {
            blurProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = BlurDurationMillis),
            )
        }
        effectCycle.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = EffectCycleMillis, easing = LinearEasing),
            ),
        )
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing12),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .weight(weight = 1f)
                .fillMaxWidth()
                .onGloballyPositioned { onImageAreaPlaced(it.boundsInRoot()) },
            contentAlignment = Alignment.Center,
        ) {
            // 영역의 비율을 사진과 맞춰, 그린 위치를 그대로 사진 좌표 비율로 바꾼다.
            Box(
                modifier = Modifier
                    .aspectRatio(ratio = image.width.toFloat() / image.height)
                    .pointerInput(key1 = image, key2 = canSelect) {
                        if (!canSelect) return@pointerInput
                        detectPrompt(
                            onDraw = {
                                drawing = it
                                if (it.isNotEmpty()) currentOnSelectionStart()
                            },
                            onComplete = {
                                currentOnSelectionStart()
                                currentOnPromptGiven(it)
                            },
                        )
                    },
            ) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "선택한 사진",
                    modifier = Modifier
                        .fillMaxSize()
                        // 흐림 정도는 그릴 때 읽는다. Android 12 미만에서는 흐려지지 않는다.
                        .graphicsLayer {
                            val radius = ScoopBlur.blur10.toPx() * blurProgress.value
                            renderEffect = if (radius > 0f) {
                                BlurEffect(
                                    radiusX = radius,
                                    radiusY = radius,
                                    edgeTreatment = TileMode.Decal,
                                )
                            } else {
                                null
                            }
                        },
                )
                if (selection != null && cutoutBitmap != null) {
                    // 저장하면 이 객체가 스티커 목록의 칸으로 옮겨 가므로 객체 크기만 차지한다.
                    Image(
                        bitmap = cutoutBitmap,
                        contentDescription = "선택한 객체",
                        modifier = Modifier
                            .placeInImage(cutout = selection.cutout, imageWidth = image.width)
                            .navSharedBounds(key = myStickerSharedKey(stickerId = selection.cutout.id)),
                        contentScale = ContentScale.FillBounds,
                    )
                }
                // 추출한 객체가 너무 가늘면 테두리가 없을 수 있다.
                if (selection != null && selection.contours.isNotEmpty()) {
                    CutoutEffect(
                        selection = selection,
                        imageWidth = image.width,
                        cycle = { effectCycle.value },
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = blurProgress.value },
                    )
                }
                val extractingPrompt = uiState.extractingPrompt
                when {
                    extractingPrompt != null -> DrawnOutline(
                        points = extractingPrompt.drawnPoints(
                            imageWidth = image.width,
                            imageHeight = image.height,
                        ),
                        modifier = Modifier.fillMaxSize(),
                    )

                    drawing.isNotEmpty() -> DrawnOutline(
                        points = drawing,
                        modifier = Modifier.fillMaxSize(),
                    )

                    else -> MorphOutline(
                        morphs = morphs,
                        progress = { morphProgress.value },
                        // 테두리로 바뀐 선은 배경이 흐려지는 동안 도는 빛에 자리를 넘긴다.
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = 1f - blurProgress.value },
                    )
                }
            }
        }
        StatusText(
            text = when {
                uiState.isLoadingImage -> "사진을 불러오고 있어요"
                uiState.extractingPrompt != null -> "객체를 추출하고 있어요"
                uiState.error != null -> uiState.error.message()
                else -> ""
            },
        )
        DetailActionBar(
            iconResId = ResourceR.drawable.ic_reset,
            iconContentDescription = "선택 초기화",
            onIconClick = onResetClick,
            actionText = if (selection == null) "내 사진으로 꾸미기" else "내 스티커로 저장하기",
            onActionClick = onSaveClick,
            modifier = Modifier.padding(bottom = ScoopSpacing.spacing12),
            isActionEnabled = selection != null,
        )
    }
}

/** 사진 너비가 [imageWidth]픽셀인 영역을 채운 부모에서, [cutout]이 잘려 나온 자리에 놓는다. */
private fun Modifier.placeInImage(cutout: Cutout, imageWidth: Int): Modifier =
    layout { measurable, constraints ->
        val bounds = cutout.boundsIn(
            areaWidth = constraints.maxWidth.toFloat(),
            imageWidth = imageWidth,
        )
        val placeable = measurable.measure(
            constraints = Constraints.fixed(width = bounds.width, height = bounds.height),
        )
        layout(width = constraints.maxWidth, height = constraints.maxHeight) {
            placeable.place(position = bounds.topLeft)
        }
    }

/** 너비가 [imageWidth]픽셀인 사진을 너비 [areaWidth]인 영역에 채웠을 때, 객체가 잘려 나온 자리. */
internal fun Cutout.boundsIn(areaWidth: Float, imageWidth: Int): IntRect {
    val scale = areaWidth / imageWidth
    return IntRect(
        offset = IntOffset(x = (left * scale).roundToInt(), y = (top * scale).roundToInt()),
        size = IntSize(
            width = (bitmap.width * scale).roundToInt(),
            height = (bitmap.height * scale).roundToInt(),
        ),
    )
}

private fun PointerInputScope.toImagePoint(offset: Offset): ImagePoint = ImagePoint(
    x = (offset.x / size.width).coerceIn(minimumValue = 0f, maximumValue = 1f),
    y = (offset.y / size.height).coerceIn(minimumValue = 0f, maximumValue = 1f),
)

/**
 * 움직이지 않고 떼면 탭, 끌면 그린 모양에 따라 올가미나 칠하기로 전달한다. 오래 눌렀다 떼도 탭이다.
 *
 * @param onDraw 그리는 동안의 경로. 손을 떼거나 취소하면 빈 목록을 전달한다.
 */
private suspend fun PointerInputScope.detectPrompt(
    onDraw: (List<ImagePoint>) -> Unit,
    onComplete: (Prompt) -> Unit,
) = awaitEachGesture {
    val down = awaitFirstDown()
    val start = toImagePoint(offset = down.position)
    val dragStart = awaitTouchSlopOrCancellation(pointerId = down.id) { change, _ ->
        change.consume()
    }
    if (dragStart == null) {
        // 움직이지 않았어도 다른 곳에서 제스처를 가져갔으면 탭이 아니다.
        val change = currentEvent.changes.firstOrNull { it.id == down.id }
        if (change != null && !change.pressed && !change.isConsumed) {
            onComplete(Prompt.Tap(point = start))
        }
        return@awaitEachGesture
    }

    val points = mutableListOf(start, toImagePoint(offset = dragStart.position))
    onDraw(points.toList())
    val isCompleted = drag(pointerId = dragStart.id) { change ->
        change.consume()
        points.add(element = toImagePoint(offset = change.position))
        onDraw(points.toList())
    }
    if (isCompleted) {
        val isTooShort = points.maxOf { it.x } - points.minOf { it.x } < MinDragSpan &&
                points.maxOf { it.y } - points.minOf { it.y } < MinDragSpan
        onComplete(
            if (isTooShort) {
                Prompt.Tap(point = start)
            } else {
                // 영역의 비율이 사진과 같으므로 화면 크기로 판정해도 된다.
                dragPromptOf(points = points.toList(), width = size.width, height = size.height)
            },
        )
    }
    onDraw(emptyList())
}

/** 손가락이 지나간 자리만 그린다. 시작점과 끝점은 잇지 않는다. */
@Composable
private fun DrawnOutline(
    points: List<ImagePoint>,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val offsets = points.map { toOffset(x = it.x, y = it.y) }
        drawLassoPath(path = Path().apply { addLines(points = offsets) })
    }
}

/** [progress]는 그릴 때 읽는다. */
@Composable
private fun MorphOutline(
    morphs: List<LassoMorph>,
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val fraction = progress()
        // 이어서 나타나는 도는 빛과 겹치도록, 선의 안쪽이 객체 테두리에 닿을 만큼 바깥으로 민다.
        val shift = LassoWidth.toPx() / 2f * fraction
        // 조각마다 따로 그리면 겹친 동안 그림자가 진해지므로 하나의 경로로 모은다.
        val path = Path()
        morphs.forEach { morph ->
            path.addLines(
                points = morph.from.indices.map { index ->
                    val from = morph.from[index]
                    val to = morph.to[index]
                    lerp(
                        start = toOffset(x = from.x, y = from.y),
                        stop = toOffset(x = to.x, y = to.y),
                        fraction = fraction,
                    ) + morph.outward[index] * shift
                },
            )
        }
        drawLassoPath(path = path)
    }
}

private fun DrawScope.toOffset(x: Float, y: Float): Offset =
    Offset(x = x * size.width, y = y * size.height)

private fun Path.addLines(points: List<Offset>) {
    moveTo(x = points.first().x, y = points.first().y)
    points.drop(n = 1).forEach { lineTo(x = it.x, y = it.y) }
}

/** 밝은 사진에서도 보이도록 옅은 그림자를 두른 흰 선으로 그린다. */
private fun DrawScope.drawLassoPath(path: Path) {
    // Compose의 그리기 함수에는 선 그림자가 없어 Android Paint를 쓴다.
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = ScoopColors.textOnPhoto.toArgb()
        strokeWidth = LassoWidth.toPx()
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        setShadowLayer(LassoShadowRadius.toPx(), 0f, 0f, LassoShadowColor.toArgb())
    }
    drawIntoCanvas { it.nativeCanvas.drawPath(path.asAndroidPath(), paint) }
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
    IntakeError.ObjectNotFound -> "객체를 찾지 못했어요. 다시 선택해 주세요"
    IntakeError.ExtractionFailed -> "객체를 추출하지 못했어요"
    IntakeError.SaveFailed -> "스티커를 저장하지 못했어요"
}

@Preview(name = "IntakeScreen")
@Composable
private fun IntakeScreenPreview() {
    IntakeScreen(uiState = IntakeUiState(), sendEvent = {}, onPickImageClick = {})
}
