package com.hachiware.scoop.feature.edit.impl

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.feature.edit.impl.component.EditActionButtonSize
import com.hachiware.scoop.feature.edit.impl.component.EditBackButton
import com.hachiware.scoop.feature.edit.impl.component.EditExitPopup
import com.hachiware.scoop.feature.edit.impl.component.EditSaveResultArea
import com.hachiware.scoop.feature.edit.impl.component.EditStickerLayer
import com.hachiware.scoop.feature.edit.impl.component.EditStickerPanel
import com.hachiware.scoop.feature.edit.impl.component.InstagramNotInstalledPopup
import com.hachiware.scoop.feature.edit.impl.component.LayoutCoordinatesHolder
import com.hachiware.scoop.feature.edit.impl.component.NextButton
import com.hachiware.scoop.feature.edit.impl.component.PrimaryActionButton
import com.hachiware.scoop.feature.edit.impl.component.RedoButton
import com.hachiware.scoop.feature.edit.impl.component.SecondaryActionButton
import com.hachiware.scoop.feature.edit.impl.component.ShareTextButton
import com.hachiware.scoop.feature.edit.impl.component.StickerChip
import com.hachiware.scoop.feature.edit.impl.component.StickerDeleteArea
import com.hachiware.scoop.feature.edit.impl.component.StickerDeleteState
import com.hachiware.scoop.feature.edit.impl.component.StickerLayerCallbacks
import com.hachiware.scoop.feature.edit.impl.component.TemplateChip
import com.hachiware.scoop.feature.edit.impl.component.UndoButton
import com.hachiware.scoop.feature.edit.impl.component.rememberStickerDeleteState
import com.hachiware.scoop.feature.edit.impl.contract.EditMode
import com.hachiware.scoop.feature.edit.impl.contract.EditUiState
import com.hachiware.scoop.feature.edit.impl.contract.StickerCategory

private const val BackgroundScale = 1.2f
private const val BackgroundAlpha = 0.7f
private val BackgroundBlurRadius = 120.dp

private val BottomBarBottomSpacing = 50.dp

private const val ModeTransitionMillis = 300

/** 저장·공유와 스티커 단계에서 사진을 줄이는 좌우 여백이다. */
private val ShrunkCanvasHorizontalPadding = ScoopSpacing.spacing16

/** 캔버스 크기와 하단 영역이 함께 움직이도록 같은 애니메이션 명세를 쓴다. */
private fun <T> modeTransitionSpec(): FiniteAnimationSpec<T> =
    tween(durationMillis = ModeTransitionMillis, easing = FastOutSlowInEasing)

/** 캔버스 컨테이너는 아래쪽 모서리만 둥글다. */
private val CanvasContainerShape = RoundedCornerShape(
    bottomStart = ScoopRadius.radius24,
    bottomEnd = ScoopRadius.radius24,
)

/**
 * 편집 화면의 본문을 표시한다.
 *
 * 위쪽은 흐린 사진 배경 위에 캔버스를 깔고 뒤로 가기, 실행 취소·다시 실행 버튼을 띄운 컨테이너이고,
 * 아래쪽은 도구 칩과 다음 버튼을 둔 하단 바이다. [EditMode.Sharing]과 [EditMode.Sticker]에서는 하단 바 대신
 * 저장·공유 영역이나 스티커 영역이 아래에서 밀려 들어오고, 그만큼 컨테이너와 사진이 줄어든다.
 * 실행 취소·다시 실행 버튼은 저장·공유 단계에서만 사라진다. 스티커 단계에서 컨테이너의 빈 곳을 탭하면
 * 편집 단계로 돌아간다. 스티커를 길게 누르면 [StickerDeleteArea]가
 * 화면 아래쪽에 삭제 영역을 겹친다. [EditUiState.isExitPopupVisible]이면 편집 중단 팝업을,
 * [EditUiState.isInstagramPopupVisible]이면 인스타그램 미설치 팝업을 띄운다. 배경이 상태 바 뒤까지 이어지는 전체 화면이라
 * 시스템 바 인셋은 캔버스·뒤로 가기 버튼과 하단 영역에만 적용한다. [EditUiState.saveResult]가 있으면
 * [EditSaveResultArea]가 화면 아래쪽에 저장 결과를 겹친다.
 */
@Composable
internal fun EditScreen(
    uiState: EditUiState,
    onBackClick: () -> Unit,
    onExitPopupDismiss: () -> Unit,
    onExitConfirm: () -> Unit,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    onTemplateClick: () -> Unit,
    onStickerClick: () -> Unit,
    onNextClick: () -> Unit,
    onSavePhotoClick: () -> Unit,
    onSaveResultDismiss: () -> Unit,
    onOpenSavedImageClick: () -> Unit,
    onInstagramShareClick: () -> Unit,
    onInstagramPopupDismiss: () -> Unit,
    onPlayStoreClick: () -> Unit,
    onShareClick: () -> Unit,
    onStickerCategoryClick: (StickerCategory) -> Unit,
    onStickerSelect: (stickerKey: String) -> Unit,
    stickerCallbacks: StickerLayerCallbacks,
) {
    val canvasHorizontalPadding = animateDpAsState(
        targetValue = when (uiState.mode) {
            EditMode.Editing -> 0.dp
            EditMode.Sharing, EditMode.Sticker -> ShrunkCanvasHorizontalPadding
        },
        animationSpec = modeTransitionSpec(),
        label = "CanvasHorizontalPadding",
    )

    val deleteState = rememberStickerDeleteState()
    val canvasAreaCoordinates = remember { LayoutCoordinatesHolder() }
    val currentStickerCallbacks by rememberUpdatedState(newValue = stickerCallbacks)

    EditSaveResultArea(
        result = uiState.saveResult,
        onOpenClick = onOpenSavedImageClick,
        onDismiss = onSaveResultDismiss,
        modifier = Modifier.fillMaxSize(),
    ) {
        StickerDeleteArea(
            state = deleteState,
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = ScoopColors.bgBase),
            ) {
                Box(
                    modifier = Modifier
                        .weight(weight = 1f)
                        .fillMaxWidth()
                        .clip(shape = CanvasContainerShape)
                        .onPlaced { coordinates -> canvasAreaCoordinates.value = coordinates }
                        // 사진 바깥의 빈 곳이다. 사진 안과 스티커·버튼의 탭은 자식이 먼저 소비한다.
                        .then(
                            other = if (uiState.mode == EditMode.Sticker) {
                                Modifier.pointerInput(key1 = Unit) {
                                    detectTapGestures { currentStickerCallbacks.onCanvasTap() }
                                }
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    EditBackground(
                        imageUri = uiState.imageUri,
                        modifier = Modifier.matchParentSize(),
                    )
                    EditCanvas(
                        imageUri = uiState.imageUri,
                        stickers = uiState.stickers,
                        selectedStickerId = uiState.selectedStickerId,
                        stickerInteractive = uiState.mode != EditMode.Sharing,
                        stickerCallbacks = stickerCallbacks,
                        deleteState = deleteState,
                        movableArea = { canvasAreaCoordinates.value },
                        modifier = Modifier
                            .fillMaxSize()
                            .horizontalPadding { canvasHorizontalPadding.value },
                    )
                    EditBackButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .align(alignment = Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(start = ScoopSpacing.spacing8, top = ScoopSpacing.spacing4),
                    )
                    EditHistoryButtons(
                        visible = uiState.mode != EditMode.Sharing,
                        canUndo = uiState.history.canUndo,
                        canRedo = uiState.history.canRedo,
                        onUndoClick = onUndoClick,
                        onRedoClick = onRedoClick,
                        modifier = Modifier.align(alignment = Alignment.BottomStart),
                    )
                }
                AnimatedContent(
                    targetState = uiState.mode,
                    modifier = Modifier.fillMaxWidth(),
                    transitionSpec = {
                        slideInVertically(animationSpec = modeTransitionSpec()) { height -> height }
                            .togetherWith(exit = fadeOut(animationSpec = modeTransitionSpec()))
                            .using(sizeTransform = SizeTransform { _, _ -> modeTransitionSpec() })
                    },
                    label = "EditBottomArea",
                ) { mode ->
                    when (mode) {
                        EditMode.Editing -> EditBottomBar(
                            onTemplateClick = onTemplateClick,
                            onStickerClick = onStickerClick,
                            onNextClick = onNextClick,
                        )

                        EditMode.Sharing -> EditSharePanel(
                            onSavePhotoClick = onSavePhotoClick,
                            onInstagramShareClick = onInstagramShareClick,
                            onShareClick = onShareClick,
                        )

                        EditMode.Sticker -> EditStickerPanel(
                            selectedCategory = uiState.stickerCategory,
                            onCategoryClick = onStickerCategoryClick,
                            onStickerClick = onStickerSelect,
                        )
                    }
                }
            }
        }
    }

    if (uiState.isExitPopupVisible) {
        Dialog(
            onDismissRequest = onExitPopupDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            EditExitPopup(
                onKeepEditingClick = onExitPopupDismiss,
                onExitClick = onExitConfirm,
                modifier = Modifier.padding(horizontal = ScoopSpacing.spacing24),
            )
        }
    }

    if (uiState.isInstagramPopupVisible) {
        Dialog(
            onDismissRequest = onInstagramPopupDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            InstagramNotInstalledPopup(
                onMoveToPlayStoreClick = onPlayStoreClick,
                onExitClick = onInstagramPopupDismiss,
                modifier = Modifier.padding(horizontal = ScoopSpacing.spacing24),
            )
        }
    }
}

private fun Modifier.horizontalPadding(padding: () -> Dp): Modifier =
    layout { measurable, constraints ->
        val paddingPx = padding().roundToPx()
        val placeable =
            measurable.measure(constraints = constraints.offset(horizontal = -paddingPx * 2))
        layout(
            width = constraints.constrainWidth(width = placeable.width + paddingPx * 2),
            height = placeable.height,
        ) {
            placeable.place(x = paddingPx, y = 0)
        }
    }

@Composable
private fun EditHistoryButtons(
    visible: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = modeTransitionSpec()),
        exit = fadeOut(animationSpec = modeTransitionSpec()),
    ) {
        Row(
            modifier = Modifier
                .padding(all = ScoopLayout.screenPadding)
                // 비활성 버튼의 탭이 뒤의 캔버스로 넘어가지 않게 막는다.
                .pointerInput(key1 = Unit) { detectTapGestures {} },
            horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
        ) {
            UndoButton(onClick = onUndoClick, enabled = canUndo)
            RedoButton(onClick = onRedoClick, enabled = canRedo)
        }
    }
}

/**
 * 원본 사진을 1.2배로 키워 120dp 블러를 걸고 70% 불투명도로 깐 배경이다. 사진 아래에는 흰색을 깐다.
 * 블러는 Android 12(API 31) 이상에서만 적용되고 그보다 낮은 버전에서는 흐려지지 않는다.
 */
@Composable
private fun EditBackground(
    imageUri: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.background(color = ScoopColors.bgInverse)) {
        // 수정자는 바깥에서 안쪽 순서로 적용된다. 확대한 사진을 블러 레이어가 흐리고, 그 결과에 불투명도를 입힌다.
        AsyncImage(
            model = imageUri,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .alpha(alpha = BackgroundAlpha)
                .blur(radius = BackgroundBlurRadius)
                .scale(scale = BackgroundScale),
            contentScale = ContentScale.Crop,
        )
    }
}

/**
 * 컨테이너(블러 배경 영역) 전체 높이의 가운데에 사진을 놓는다. 사진은 폭에 꽉 채우고 높이는 사진 비율을 따르며,
 * 컨테이너보다 길면 잘리지 않도록 높이에 맞춰 줄어든다. 사진이 상태 바 뒤로 들어가지 않도록 위아래에 같은 크기의
 * 상태 바 높이만큼 여백을 두어 가운데 위치는 유지한다.
 *
 * 사진을 불러와 비율을 알면 사진과 스티커 레이어를 같은 비율의 영역에 겹쳐, 스티커 좌표가 사진 표시 영역과 일치하고
 * 캔버스가 줄어들 때 함께 비례로 줄어든다.
 */
@Composable
private fun EditCanvas(
    imageUri: String,
    stickers: List<PlacedSticker>,
    selectedStickerId: Long?,
    stickerInteractive: Boolean,
    stickerCallbacks: StickerLayerCallbacks,
    deleteState: StickerDeleteState,
    movableArea: () -> LayoutCoordinates?,
    modifier: Modifier = Modifier,
) {
    val statusBarInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var imageAspectRatio by remember(imageUri) { mutableStateOf<Float?>(value = null) }
    val aspectRatio = imageAspectRatio

    Box(
        modifier = modifier.padding(vertical = statusBarInset),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = if (aspectRatio == null) Modifier.fillMaxWidth() else Modifier.aspectRatio(
                ratio = aspectRatio
            )
        ) {
            AsyncImage(
                model = imageUri,
                contentDescription = "편집 중인 사진",
                modifier = if (aspectRatio == null) Modifier.fillMaxWidth() else Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                onSuccess = { state ->
                    val size = state.painter.intrinsicSize
                    if (size.isSpecified && size.width > 0f && size.height > 0f) {
                        imageAspectRatio = size.width / size.height
                    }
                },
            )
            if (aspectRatio != null) {
                EditStickerLayer(
                    stickers = stickers,
                    selectedStickerId = selectedStickerId,
                    interactive = stickerInteractive,
                    callbacks = stickerCallbacks,
                    deleteState = deleteState,
                    movableArea = movableArea,
                    modifier = Modifier.matchParentSize(),
                )
            }
        }
    }
}

@Composable
private fun EditBottomBar(
    onTemplateClick: () -> Unit,
    onStickerClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = ScoopLayout.screenPadding,
                top = ScoopSpacing.spacing20,
                end = ScoopLayout.screenPadding,
                bottom = maxOf(navigationBarInset, BottomBarBottomSpacing),
            ),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TemplateChip(onClick = onTemplateClick)
        StickerChip(onClick = onStickerClick)
        Spacer(modifier = Modifier.weight(weight = 1f))
        NextButton(onClick = onNextClick)
    }
}

/** 사진 저장, 인스타그램 스토리 공유, 공유하기를 세로로 둔 저장·공유 영역이다. */
@Composable
private fun EditSharePanel(
    onSavePhotoClick: () -> Unit,
    onInstagramShareClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = ScoopLayout.screenPadding,
                top = ScoopSpacing.spacing24,
                end = ScoopLayout.screenPadding,
                bottom = maxOf(navigationBarInset, ScoopSpacing.spacing40),
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PrimaryActionButton(
            text = "사진 저장",
            onClick = onSavePhotoClick,
            size = EditActionButtonSize.Medium,
        )
        Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing12))
        SecondaryActionButton(text = "인스타그램 스토리로 공유", onClick = onInstagramShareClick)
        ShareTextButton(onClick = onShareClick)
    }
}

@Preview(name = "EditScreen", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun EditScreenPreview() {
    EditScreen(
        uiState = EditUiState(),
        onBackClick = {},
        onExitPopupDismiss = {},
        onExitConfirm = {},
        onUndoClick = {},
        onRedoClick = {},
        onTemplateClick = {},
        onStickerClick = {},
        onNextClick = {},
        onSavePhotoClick = {},
        onSaveResultDismiss = {},
        onOpenSavedImageClick = {},
        onInstagramShareClick = {},
        onInstagramPopupDismiss = {},
        onPlayStoreClick = {},
        onShareClick = {},
        onStickerCategoryClick = {},
        onStickerSelect = {},
        stickerCallbacks = StickerLayerCallbacks.None,
    )
}

@Preview(name = "EditScreen Sharing", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun EditScreenSharingPreview() {
    EditScreen(
        uiState = EditUiState(mode = EditMode.Sharing),
        onBackClick = {},
        onExitPopupDismiss = {},
        onExitConfirm = {},
        onUndoClick = {},
        onRedoClick = {},
        onTemplateClick = {},
        onStickerClick = {},
        onNextClick = {},
        onSavePhotoClick = {},
        onSaveResultDismiss = {},
        onOpenSavedImageClick = {},
        onInstagramShareClick = {},
        onInstagramPopupDismiss = {},
        onPlayStoreClick = {},
        onShareClick = {},
        onStickerCategoryClick = {},
        onStickerSelect = {},
        stickerCallbacks = StickerLayerCallbacks.None,
    )
}

@Preview(name = "EditScreen Sticker", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun EditScreenStickerPreview() {
    EditScreen(
        uiState = EditUiState(mode = EditMode.Sticker),
        onBackClick = {},
        onExitPopupDismiss = {},
        onExitConfirm = {},
        onUndoClick = {},
        onRedoClick = {},
        onTemplateClick = {},
        onStickerClick = {},
        onNextClick = {},
        onSavePhotoClick = {},
        onSaveResultDismiss = {},
        onOpenSavedImageClick = {},
        onInstagramShareClick = {},
        onInstagramPopupDismiss = {},
        onPlayStoreClick = {},
        onShareClick = {},
        onStickerCategoryClick = {},
        onStickerSelect = {},
        stickerCallbacks = StickerLayerCallbacks.None,
    )
}
