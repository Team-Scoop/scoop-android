package com.hachiware.scoop.feature.intake.demo.lab

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.intake.demo.lab.contract.CutoutLabEvent
import com.hachiware.scoop.feature.intake.demo.lab.contract.CutoutLabSideEffect
import com.hachiware.scoop.feature.intake.demo.lab.contract.CutoutLabUiState
import com.hachiware.scoop.feature.intake.demo.lab.contract.LabView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

private const val MaxImageCount = 50
private const val ObjectTint = 0xFF2979
private const val ObjectTintAlpha = 130

private val PromptRadius = 7.dp
private val OutlineWidth = 2.dp
private val LassoWidth = 3.dp
private val LassoDash = 8.dp
private val PaintWidth = 14.dp
private const val PaintAlpha = 0.6f

// 이보다 좁게 끈 것은 탭하다 손가락이 밀린 것으로 본다(사진 크기에 대한 비율).
private const val MinDragSpan = 0.03f
private val CheckerSize = 12.dp
private val PromptColor = Color(color = 0xFF00E676)

@Serializable
internal data object CutoutLabKey : NavKey

@Composable
internal fun CutoutLabRoute(onLassoClick: () -> Unit) {
    val viewModel = hiltViewModel<CutoutLabViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = MaxImageCount),
        onResult = { uris ->
            viewModel.sendEvent(
                event = CutoutLabEvent.ImagesPicked(imageUris = uris.map { it.toString() }),
            )
        },
    )

    TrackSideEffect(
        sideEffect = viewModel.sideEffect,
        prepareImage = viewModel::prepareImage,
        extractObject = viewModel::extractObject,
        logDragJudgement = viewModel::logDragJudgement,
    )
    MaterialTheme(colorScheme = darkColorScheme()) {
        CutoutLabScreen(
            uiState = uiState,
            sendEvent = viewModel::sendEvent,
            onPickClick = {
                photoPicker.launch(
                    input = PickVisualMediaRequest(
                        mediaType = ActivityResultContracts.PickVisualMedia.ImageOnly,
                    ),
                )
            },
            onLassoClick = onLassoClick,
        )
    }
}

@Composable
private fun TrackSideEffect(
    sideEffect: Flow<CutoutLabSideEffect>,
    prepareImage: (photoId: Int, imageUri: String, method: CutoutMethod) -> Unit,
    extractObject: (photoId: Int, image: Bitmap, prompt: Prompt, options: CutoutOptions) -> Unit,
    logDragJudgement: (judgement: DragJudgement) -> Unit,
) {
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                is CutoutLabSideEffect.PrepareImage ->
                    prepareImage(effect.photoId, effect.imageUri, effect.method)

                is CutoutLabSideEffect.ExtractObject ->
                    extractObject(effect.photoId, effect.image, effect.prompt, effect.options)

                is CutoutLabSideEffect.LogDragJudgement -> logDragJudgement(effect.judgement)
            }
        }
    }
}

@Composable
private fun CutoutLabScreen(
    uiState: CutoutLabUiState,
    sendEvent: (CutoutLabEvent) -> Unit,
    onPickClick: () -> Unit,
    onLassoClick: () -> Unit,
) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = innerPadding)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(space = 4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(onClick = onPickClick) { Text(text = "사진 고르기") }
                if (uiState.imageUris.isNotEmpty()) {
                    TextButton(
                        onClick = { sendEvent(CutoutLabEvent.IndexChanged(index = uiState.index - 1)) },
                        enabled = uiState.index > 0,
                    ) { Text(text = "이전") }
                    Text(text = "${uiState.index + 1}/${uiState.imageUris.size}")
                    TextButton(
                        onClick = { sendEvent(CutoutLabEvent.IndexChanged(index = uiState.index + 1)) },
                        enabled = uiState.index < uiState.imageUris.lastIndex,
                    ) { Text(text = "다음") }
                }
                TextButton(onClick = onLassoClick) { Text(text = "올가미") }
            }
            Box(
                modifier = Modifier
                    .weight(weight = 1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val image = uiState.image
                val result = uiState.result
                when {
                    image == null -> if (!uiState.isPreparing) {
                        Text(text = "사진을 고른 뒤 객체를 탭하거나 끌어서 고르세요")
                    }

                    result != null && uiState.view == LabView.Cutout -> CutoutPreview(result = result)
                    else -> PromptArea(
                        image = image,
                        uiState = uiState,
                        onTap = { sendEvent(CutoutLabEvent.Tapped(point = it)) },
                        onDrag = { sendEvent(CutoutLabEvent.Dragged(path = it)) },
                    )
                }
                if (uiState.isBusy) CircularProgressIndicator()
            }
            ChipRow {
                LabView.entries.forEach { view ->
                    FilterChip(
                        selected = uiState.view == view,
                        onClick = { sendEvent(CutoutLabEvent.ViewChanged(view = view)) },
                        label = { Text(text = view.label) },
                    )
                }
            }
            OptionChips(
                options = uiState.options,
                isEnabled = !uiState.isBusy,
                onOptionsChange = { sendEvent(CutoutLabEvent.OptionsChanged(options = it)) },
            )
            Text(
                text = uiState.report(),
                modifier = Modifier.padding(bottom = 8.dp),
                minLines = 6,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun OptionChips(
    options: CutoutOptions,
    isEnabled: Boolean,
    onOptionsChange: (CutoutOptions) -> Unit,
) {
    ChipRow {
        CutoutMethod.entries.forEach { method ->
            FilterChip(
                selected = options.method == method,
                onClick = { onOptionsChange(options.copy(method = method)) },
                label = { Text(text = method.label) },
                enabled = isEnabled,
            )
        }
    }
    ChipRow {
        FilterChip(
            selected = options.isRefineEnabled,
            onClick = {
                onOptionsChange(options.copy(isRefineEnabled = !options.isRefineEnabled))
            },
            label = { Text(text = "2차 분할") },
            enabled = isEnabled,
        )
        FilterChip(
            selected = options.isMaskHintEnabled,
            onClick = {
                onOptionsChange(options.copy(isMaskHintEnabled = !options.isMaskHintEnabled))
            },
            label = { Text(text = "1차 결과를 힌트로") },
            enabled = isEnabled && options.isRefineEnabled,
        )
        FilterChip(
            selected = options.isPostProcessEnabled,
            onClick = {
                onOptionsChange(options.copy(isPostProcessEnabled = !options.isPostProcessEnabled))
            },
            label = { Text(text = "후처리") },
            enabled = isEnabled,
        )
        FilterChip(
            selected = options.isHoleFillEnabled,
            onClick = {
                onOptionsChange(options.copy(isHoleFillEnabled = !options.isHoleFillEnabled))
            },
            label = { Text(text = "구멍 채우기") },
            enabled = isEnabled,
        )
    }
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(space = 8.dp)) { content() }
}

/** 영역의 비율을 사진과 맞춰, 가리킨 위치를 그대로 사진 좌표 비율로 바꾼다. */
@Composable
private fun PromptArea(
    image: Bitmap,
    uiState: CutoutLabUiState,
    onTap: (PromptPoint) -> Unit,
    onDrag: (DragPath) -> Unit,
) {
    val currentOnTap by rememberUpdatedState(newValue = onTap)
    val currentOnDrag by rememberUpdatedState(newValue = onDrag)
    var drawing by remember(key1 = image) { mutableStateOf<DragPath?>(value = null) }
    val imageBitmap = remember(key1 = image) { image.asImageBitmap() }
    val mask = uiState.result?.let { result ->
        if (uiState.view == LabView.Coarse) result.coarseMask else result.finalMask
    }
    val overlay by produceState<ImageBitmap?>(initialValue = null, key1 = mask) {
        value = null
        value = mask?.let {
            withContext(context = Dispatchers.Default) { it.toOverlay().asImageBitmap() }
        }
    }

    Box(
        modifier = Modifier
            .aspectRatio(ratio = image.width.toFloat() / image.height)
            .pointerInput(key1 = image) {
                detectPrompt(
                    onDraw = { drawing = it },
                    onTap = { currentOnTap(it) },
                    onDrag = { currentOnDrag(it) },
                )
            },
    ) {
        Image(
            bitmap = imageBitmap,
            contentDescription = "시험할 사진",
            modifier = Modifier.fillMaxSize(),
        )
        overlay?.let {
            Image(
                bitmap = it,
                contentDescription = "찾은 객체",
                modifier = Modifier.fillMaxSize(),
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            uiState.result?.crop?.let { crop ->
                val scale = size.width / image.width
                drawRect(
                    color = Color.Yellow,
                    topLeft = Offset(x = crop.left * scale, y = crop.top * scale),
                    size = Size(width = crop.width * scale, height = crop.height * scale),
                    style = Stroke(width = OutlineWidth.toPx()),
                )
            }
            when (val prompt = uiState.foundPrompt ?: uiState.prompt) {
                null -> Unit
                is Prompt.Tap -> drawTap(point = prompt.point)
                is Prompt.Paint -> drawPaint(points = prompt.points)
                is Prompt.Lasso -> drawLasso(points = prompt.points, isClosed = true)
            }
            drawing?.let { path ->
                when (path.judgement.shape) {
                    DragShape.Lasso -> {
                        drawClosingLine(points = path.points)
                        drawLasso(points = path.points, isClosed = false)
                    }

                    DragShape.Paint -> drawPaint(points = path.points)
                }
            }
        }
    }
}

/**
 * 움직이지 않고 떼면 탭, 끌면 선으로 전달한다.
 *
 * @param onDraw 끄는 동안의 경로. 손을 떼거나 취소하면 null을 전달한다.
 * @param onDrag 완성한 경로. 끄는 동안 마지막으로 보여 준 판정을 그대로 담는다.
 */
private suspend fun PointerInputScope.detectPrompt(
    onDraw: (DragPath?) -> Unit,
    onTap: (PromptPoint) -> Unit,
    onDrag: (DragPath) -> Unit,
) = awaitEachGesture {
    val down = awaitFirstDown()
    val start = toPromptPoint(offset = down.position)
    val points = mutableListOf(start)
    val dragStart = awaitTouchSlopOrCancellation(pointerId = down.id) { change, _ ->
        change.consume()
    }
    if (dragStart == null) {
        // 움직이지 않았어도 다른 곳에서 제스처를 가져갔으면 탭이 아니다.
        val change = currentEvent.changes.firstOrNull { it.id == down.id }
        if (change != null && !change.pressed && !change.isConsumed) onTap(start)
        return@awaitEachGesture
    }

    fun extend(previous: DragShape?, position: Offset): DragPath {
        points.add(element = toPromptPoint(offset = position))
        // 영역의 비율이 사진과 같으므로 화면 크기로 판정해도 된다.
        val judgement = judgeDrag(
            points = points,
            width = size.width,
            height = size.height,
            previous = previous,
        )
        return DragPath(points = points.toList(), judgement = judgement).also(block = onDraw)
    }

    var path = extend(previous = null, position = dragStart.position)
    val isCompleted = drag(pointerId = dragStart.id) { change ->
        change.consume()
        path = extend(previous = path.judgement.shape, position = change.position)
    }
    onDraw(null)
    if (!isCompleted) return@awaitEachGesture
    val isTooShort = points.maxOf { it.x } - points.minOf { it.x } < MinDragSpan &&
            points.maxOf { it.y } - points.minOf { it.y } < MinDragSpan
    if (isTooShort) onTap(start) else onDrag(path)
}

private fun PointerInputScope.toPromptPoint(offset: Offset): PromptPoint = PromptPoint(
    x = (offset.x / size.width).coerceIn(minimumValue = 0f, maximumValue = 1f),
    y = (offset.y / size.height).coerceIn(minimumValue = 0f, maximumValue = 1f),
)

private fun DrawScope.drawTap(point: PromptPoint) {
    val center = Offset(x = point.x * size.width, y = point.y * size.height)
    drawCircle(color = PromptColor, radius = PromptRadius.toPx(), center = center)
    drawCircle(
        color = Color.Black,
        radius = PromptRadius.toPx(),
        center = center,
        style = Stroke(width = OutlineWidth.toPx()),
    )
}

private fun DrawScope.drawPaint(points: List<PromptPoint>) = drawPath(
    path = toPath(points = points),
    color = PromptColor,
    alpha = PaintAlpha,
    style = Stroke(
        width = PaintWidth.toPx(),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
    ),
)

private fun DrawScope.drawLasso(points: List<PromptPoint>, isClosed: Boolean) =
    drawPath(
        path = toPath(points = points).apply { if (isClosed) close() },
        color = PromptColor,
        style = Stroke(width = LassoWidth.toPx(), join = StrokeJoin.Round),
    )

/** 손을 떼면 이어질 끝점과 시작점 사이를 점선으로 보여 준다. */
private fun DrawScope.drawClosingLine(points: List<PromptPoint>) = drawPath(
    path = toPath(points = listOf(points.last(), points.first())),
    color = PromptColor,
    style = Stroke(
        width = LassoWidth.toPx(),
        pathEffect = PathEffect.dashPathEffect(
            intervals = floatArrayOf(LassoDash.toPx(), LassoDash.toPx()),
        ),
    ),
)

private fun DrawScope.toPath(points: List<PromptPoint>): Path = Path().apply {
    points.forEachIndexed { index, point ->
        val x = point.x * size.width
        val y = point.y * size.height
        if (index == 0) moveTo(x = x, y = y) else lineTo(x = x, y = y)
    }
}

/** 남은 배경색이 눈에 띄도록 체크무늬 위에 객체만 크게 보여 준다. */
@Composable
private fun CutoutPreview(result: CutoutResult) {
    val cutout = remember(key1 = result) { result.cutout.asImageBitmap() }
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds(),
    ) {
        val cell = CheckerSize.toPx()
        drawRect(color = Color.White)
        for (row in 0..(size.height / cell).toInt()) {
            for (column in 0..(size.width / cell).toInt()) {
                if ((row + column) % 2 == 0) continue
                drawRect(
                    color = Color.LightGray,
                    topLeft = Offset(x = column * cell, y = row * cell),
                    size = Size(width = cell, height = cell),
                )
            }
        }
    }
    Image(
        bitmap = cutout,
        contentDescription = "잘라 낸 객체",
        modifier = Modifier.fillMaxSize(),
    )
}

private fun Mask.toOverlay(): Bitmap {
    val pixels = IntArray(size = values.size) { index ->
        val alpha = (opacityOf(confidence = values[index]) * ObjectTintAlpha).roundToInt()
        (alpha shl 24) or ObjectTint
    }
    return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
}

private fun CutoutLabUiState.report(): String = buildString {
    message?.let { appendLine(value = it) }
    preparation?.let {
        appendLine(value = "배경: ${it.backdropKind.label} · 고르기 전: ${it.times.toText()}")
    }
    dragJudgement?.let {
        val isFallback = prompt is Prompt.Lasso && foundPrompt is Prompt.Paint
        val suffix = if (isFallback) " → 찾지 못해 칠하기로" else ""
        appendLine(value = "끌기 판정: ${it.toText()}$suffix")
    }
    result?.let { result ->
        appendLine(value = "방식: ${result.source.label}")
        appendLine(value = "고른 뒤: ${result.times.toText()}")
        append("객체 ${result.bounds.width}x${result.bounds.height}px")
        if (result.agreement == null) {
            append(" · 확대 안 함")
        } else {
            append(" · 1·2차 일치도 ${(result.agreement * 100).roundToInt()}%")
        }
    }
}

private fun List<StageTime>.toText(): String =
    "${total().toMillisText()} (${joinToString { "${it.label} ${it.duration.toMillisText()}" }})"
