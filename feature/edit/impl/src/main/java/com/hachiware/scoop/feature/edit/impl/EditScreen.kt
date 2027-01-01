package com.hachiware.scoop.feature.edit.impl

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopActionButtonSize
import com.hachiware.scoop.core.designsystem.component.ScoopNextButton
import com.hachiware.scoop.core.designsystem.component.ScoopPrimaryActionButton
import com.hachiware.scoop.core.designsystem.component.ScoopRedoButton
import com.hachiware.scoop.core.designsystem.component.ScoopSecondaryActionButton
import com.hachiware.scoop.core.designsystem.component.ScoopUndoButton
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.domain.edit.model.ExportSize
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.domain.template.model.TemplateMood
import com.hachiware.scoop.feature.edit.impl.canvas.BackdropState
import com.hachiware.scoop.feature.edit.impl.canvas.CanvasContainerShape
import com.hachiware.scoop.feature.edit.impl.canvas.CanvasOverflowState
import com.hachiware.scoop.feature.edit.impl.canvas.EditBackButton
import com.hachiware.scoop.feature.edit.impl.canvas.EditPhoto
import com.hachiware.scoop.feature.edit.impl.canvas.EditStickerLayer
import com.hachiware.scoop.feature.edit.impl.canvas.LayoutCoordinatesHolder
import com.hachiware.scoop.feature.edit.impl.canvas.PhotoGestureTarget
import com.hachiware.scoop.feature.edit.impl.canvas.StatusBarContrast
import com.hachiware.scoop.feature.edit.impl.canvas.StickerDeleteArea
import com.hachiware.scoop.feature.edit.impl.canvas.StickerDeleteDim
import com.hachiware.scoop.feature.edit.impl.canvas.StickerDeleteState
import com.hachiware.scoop.feature.edit.impl.canvas.StickerLayerCallbacks
import com.hachiware.scoop.feature.edit.impl.canvas.boundsFromRoot
import com.hachiware.scoop.feature.edit.impl.canvas.canvasSize
import com.hachiware.scoop.feature.edit.impl.canvas.dimOutsideCanvas
import com.hachiware.scoop.feature.edit.impl.canvas.photoGestures
import com.hachiware.scoop.feature.edit.impl.canvas.rememberCanvasOverflowState
import com.hachiware.scoop.feature.edit.impl.canvas.rememberStickerDeleteState
import com.hachiware.scoop.feature.edit.impl.component.BottomDimGradient
import com.hachiware.scoop.feature.edit.impl.component.EditExitPopup
import com.hachiware.scoop.feature.edit.impl.component.EditOverflowWarning
import com.hachiware.scoop.feature.edit.impl.component.EditSaveResultArea
import com.hachiware.scoop.feature.edit.impl.component.EditStickerPanel
import com.hachiware.scoop.feature.edit.impl.component.EditTemplatePanel
import com.hachiware.scoop.feature.edit.impl.component.InstagramNotInstalledPopup
import com.hachiware.scoop.feature.edit.impl.component.ShareTextButton
import com.hachiware.scoop.feature.edit.impl.component.StickerChip
import com.hachiware.scoop.feature.edit.impl.component.TemplateChip
import com.hachiware.scoop.feature.edit.impl.contract.EditMode
import com.hachiware.scoop.feature.edit.impl.contract.EditUiState
import com.hachiware.scoop.feature.edit.impl.contract.StickerTab
import com.hachiware.scoop.feature.edit.impl.export.PhotoGradient

private val BottomBarBottomSpacing = 50.dp

private const val ModeTransitionMillis = 300
private const val BottomBarFadeInDelayMillis = 100

private val SharingCanvasHorizontalPadding = ScoopSpacing.spacing16

private val PanelDimHeight = 52.dp
private val PanelDimColor = Color.Black.copy(alpha = 0.7f)

/** 캔버스 크기와 하단 영역이 함께 움직이도록 같은 애니메이션 명세를 쓴다. */
private fun <T> modeTransitionSpec(): FiniteAnimationSpec<T> =
    tween(durationMillis = ModeTransitionMillis, easing = FastOutSlowInEasing)

/**
 * 패널은 아래에서 올라오고 아래로 내려간다.
 * 편집 버튼은 제자리에서 나타나고 사라지며, 돌아올 때는 내려가는 패널과 겹치지 않도록 패널이 비켜난 뒤에 나타난다.
 */
private fun bottomAreaTransform(targetMode: EditMode): ContentTransform =
    when (targetMode) {
        EditMode.Editing -> fadeIn(
            animationSpec = tween(
                durationMillis = ModeTransitionMillis - BottomBarFadeInDelayMillis,
                delayMillis = BottomBarFadeInDelayMillis,
                easing = FastOutSlowInEasing,
            ),
        ).togetherWith(
            exit = slideOutVertically(animationSpec = modeTransitionSpec()) { height -> height },
        )

        EditMode.Sharing, EditMode.Sticker, EditMode.Template ->
            slideInVertically(animationSpec = modeTransitionSpec()) { height -> height }
                .togetherWith(exit = fadeOut(animationSpec = modeTransitionSpec()))
    }

/** 배경이 상태 바 뒤까지 이어지는 전체 화면이라 시스템 바 인셋은 캔버스·뒤로 가기 버튼과 하단 영역에만 적용한다. */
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
    onStickerTabClick: (StickerTab) -> Unit,
    onStickerSelect: (stickerKey: String, stickerId: Long?) -> Unit,
    onAddStickerClick: () -> Unit,
    onTemplateMoodClick: (TemplateMood?) -> Unit,
    onTemplateSelect: (templateId: Long) -> Unit,
    onOverflowWarningDismiss: () -> Unit,
    stickerCallbacks: StickerLayerCallbacks,
) {
    val canvasHorizontalPadding = animateDpAsState(
        targetValue = when (uiState.mode) {
            EditMode.Editing, EditMode.Sticker, EditMode.Template -> 0.dp
            EditMode.Sharing -> SharingCanvasHorizontalPadding
        },
        animationSpec = modeTransitionSpec(),
        label = "CanvasHorizontalPadding",
    )
    val panelProgress = animateFloatAsState(
        targetValue = if (uiState.mode.isPanelOpen) 1f else 0f,
        animationSpec = modeTransitionSpec(),
        label = "PanelProgress",
    )

    val deleteState = rememberStickerDeleteState()
    val canvasAreaCoordinates = remember { LayoutCoordinatesHolder() }
    val photoGestureTarget = remember { PhotoGestureTarget() }
    val overflowState = rememberCanvasOverflowState()
    val backdropState =
        remember(key1 = overflowState) { BackdropState(overflowState = overflowState) }
    SideEffect {
        backdropState.gradient = uiState.backgroundGradient
        backdropState.photoLuminance = uiState.photoLuminance
        backdropState.stickerOrder = uiState.stickers.map { sticker -> sticker.id }
    }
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
                        // 끄는 스티커가 삭제 영역까지 이어서 보이도록 그동안만 자르지 않는다.
                        .graphicsLayer {
                            shape = CanvasContainerShape
                            clip = !deleteState.isActive
                        }
                        .onPlaced { coordinates -> canvasAreaCoordinates.value = coordinates }
                        .onSizeChanged { size -> overflowState.onContainerSizeChanged(size = size) }
                        // 사진과 그 바깥의 빈 곳이다. 스티커·버튼을 누른 터치는 자식이 먼저 소비한다.
                        .then(
                            other = when (uiState.mode) {
                                EditMode.Editing -> Modifier.photoGestures(
                                    target = photoGestureTarget,
                                    deleteState = deleteState,
                                )

                                EditMode.Sticker, EditMode.Template -> Modifier.pointerInput(key1 = Unit) {
                                    detectTapGestures { currentStickerCallbacks.onCanvasTap() }
                                }

                                EditMode.Sharing -> Modifier
                            },
                        ),
                ) {
                    EditBackground(
                        gradient = uiState.backgroundGradient,
                        canvasHorizontalPadding = { canvasHorizontalPadding.value },
                        outsideReach = { overflowState.outsideReach },
                        modifier = Modifier
                            .matchParentSize()
                            .clip(shape = CanvasContainerShape),
                    )
                    EditCanvas(
                        imageUri = uiState.imageUri,
                        photoTransform = uiState.photoTransform,
                        stickers = uiState.stickers,
                        selectedStickerId = uiState.selectedStickerId,
                        // 스티커나 템플릿 패널이 열려 있으면 사진과 스티커를 누른 탭도 위의 빈 곳 탭으로 처리해 패널을 닫는다.
                        interactive = uiState.mode == EditMode.Editing,
                        stickerCallbacks = stickerCallbacks,
                        deleteState = deleteState,
                        photoGestureTarget = photoGestureTarget,
                        overflowState = overflowState,
                        backdropState = backdropState,
                        movableArea = { canvasAreaCoordinates.value },
                        modifier = Modifier
                            .fillMaxSize()
                            .canvasPadding(horizontal = { canvasHorizontalPadding.value }),
                    )
                    StickerDeleteDim(
                        state = deleteState,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(shape = CanvasContainerShape),
                    )
                    StatusBarContrast(
                        state = backdropState,
                        modifier = Modifier.align(alignment = Alignment.TopCenter),
                    )
                    EditBackButton(
                        state = backdropState,
                        onClick = onBackClick,
                        modifier = Modifier
                            .align(alignment = Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(start = ScoopSpacing.spacing8, top = ScoopSpacing.spacing4),
                    )
                    EditOverflowWarning(
                        visible = uiState.isOverflowWarningVisible,
                        onDismiss = onOverflowWarningDismiss,
                        modifier = Modifier
                            .align(alignment = Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = ScoopSpacing.spacing32),
                    )
                    EditHistoryButtons(
                        visible = uiState.mode != EditMode.Sharing,
                        canUndo = uiState.history.canUndo,
                        canRedo = uiState.history.canRedo,
                        onUndoClick = onUndoClick,
                        onRedoClick = onRedoClick,
                        modifier = Modifier
                            .align(alignment = Alignment.BottomStart)
                            .graphicsLayer { alpha = deleteState.controlsAlpha },
                    )
                }
                AnimatedContent(
                    targetState = uiState.mode,
                    modifier = Modifier.fillMaxWidth(),
                    transitionSpec = {
                        bottomAreaTransform(targetMode = targetState)
                            .using(sizeTransform = SizeTransform { _, _ -> modeTransitionSpec() })
                    },
                    label = "EditBottomArea",
                ) { mode ->
                    when (mode) {
                        EditMode.Editing -> EditBottomBar(
                            onTemplateClick = onTemplateClick,
                            onStickerClick = onStickerClick,
                            onNextClick = onNextClick,
                            modifier = Modifier
                                .onPlaced { coordinates ->
                                    deleteState.onBottomBarPlaced(coordinates = coordinates)
                                }
                                .graphicsLayer { alpha = deleteState.controlsAlpha },
                        )

                        EditMode.Sharing -> EditSharePanel(
                            onSavePhotoClick = onSavePhotoClick,
                            onInstagramShareClick = onInstagramShareClick,
                            onShareClick = onShareClick,
                        )

                        EditMode.Sticker -> EditStickerPanel(
                            selectedTab = uiState.stickerTab,
                            myStickers = uiState.myStickers,
                            savedStickers = uiState.savedStickers,
                            catalogStickers = uiState.catalogStickers,
                            onAddStickerClick = onAddStickerClick,
                            onTabClick = onStickerTabClick,
                            onStickerClick = onStickerSelect,
                        )

                        EditMode.Template -> EditTemplatePanel(
                            selectedMood = uiState.selectedTemplateMood,
                            savedTemplates = uiState.savedTemplates,
                            moodTemplates = uiState.moodTemplates,
                            onMoodClick = onTemplateMoodClick,
                            onTemplateClick = onTemplateSelect,
                        )
                    }
                }
            }
            // 입력을 받지 않아 뒤의 스티커·템플릿 목록은 그대로 스크롤·선택된다.
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                BottomDimGradient(
                    heightFraction = 1f,
                    progress = { panelProgress.value },
                    modifier = Modifier.height(height = PanelDimHeight),
                    color = PanelDimColor,
                )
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

/** 여백이 움직이는 동안 리컴포지션이 일어나지 않도록 레이아웃 단계에서 읽는다. */
private fun Modifier.canvasPadding(horizontal: () -> Dp): Modifier =
    layout { measurable, constraints ->
        val horizontalPx = horizontal().roundToPx()
        val placeable = measurable.measure(
            constraints = constraints.offset(horizontal = -horizontalPx * 2),
        )
        layout(
            width = constraints.constrainWidth(width = placeable.width + horizontalPx * 2),
            height = placeable.height,
        ) {
            placeable.place(x = horizontalPx, y = 0)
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
            ScoopUndoButton(onClick = onUndoClick, enabled = canUndo)
            ScoopRedoButton(onClick = onRedoClick, enabled = canRedo)
        }
    }
}

/**
 * 결과물과 색이 같도록 그라데이션을 [EditCanvas]의 출력 영역 위아래 끝에 맞추고, 그 바깥은 양 끝 색으로 채운다.
 * 출력 영역을 놓는 규칙은 [EditCanvas]와 같아야 한다.
 */
@Composable
private fun EditBackground(
    gradient: PhotoGradient?,
    canvasHorizontalPadding: () -> Dp,
    outsideReach: () -> Float,
    modifier: Modifier = Modifier,
) {
    val top by animateColorAsState(
        targetValue = gradient?.let { Color(color = it.top) } ?: ScoopColors.bgBase,
        animationSpec = modeTransitionSpec(),
        label = "BackgroundTop",
    )
    val bottom by animateColorAsState(
        targetValue = gradient?.let { Color(color = it.bottom) } ?: ScoopColors.bgBase,
        animationSpec = modeTransitionSpec(),
        label = "BackgroundBottom",
    )

    Box(
        modifier = modifier
            .canvasPadding(horizontal = canvasHorizontalPadding)
            .statusBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .canvasSize(aspectRatio = ExportSize.Story.aspectRatio)
                .drawBehind {
                    val reach = outsideReach()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(top, bottom),
                            startY = 0f,
                            endY = size.height,
                        ),
                        topLeft = Offset(x = -reach, y = -reach),
                        size = Size(
                            width = size.width + reach * 2,
                            height = size.height + reach * 2
                        ),
                    )
                },
        )
    }
}

/**
 * 저장·공유하는 결과물과 같은 비율의 영역이다. 사진과 스티커의 좌표, 스티커 넘침 판정이 모두 이 영역을 기준으로 한다.
 * 상태 바를 뺀 자리에서 좌우나 상하 중 한쪽이 가득 차는 크기로 가운데에 놓는다. 좌우 여백은 [canvasPadding]으로 받는다.
 */
@Composable
private fun EditCanvas(
    imageUri: String,
    photoTransform: StickerTransform,
    stickers: List<PlacedSticker>,
    selectedStickerId: Long?,
    interactive: Boolean,
    stickerCallbacks: StickerLayerCallbacks,
    deleteState: StickerDeleteState,
    photoGestureTarget: PhotoGestureTarget,
    overflowState: CanvasOverflowState,
    backdropState: BackdropState,
    movableArea: () -> LayoutCoordinates?,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.statusBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        EditStickerLayer(
            stickers = stickers,
            selectedStickerId = selectedStickerId,
            interactive = interactive,
            callbacks = stickerCallbacks,
            deleteState = deleteState,
            overflowState = overflowState,
            backdropState = backdropState,
            movableArea = movableArea,
            modifier = Modifier
                .canvasSize(aspectRatio = ExportSize.Story.aspectRatio)
                .onGloballyPositioned { coordinates ->
                    backdropState.canvasBounds = coordinates.boundsFromRoot()
                }
                .dimOutsideCanvas(state = overflowState),
        ) { layerCoordinates ->
            EditPhoto(
                imageUri = imageUri,
                transform = photoTransform,
                gestureTarget = photoGestureTarget,
                callbacks = stickerCallbacks,
                deleteState = deleteState,
                overflowState = overflowState,
                backdropState = backdropState,
                layerCoordinates = layerCoordinates,
                modifier = Modifier.fillMaxSize(),
            )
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
                bottom = maxOf(a = navigationBarInset, b = BottomBarBottomSpacing),
            ),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TemplateChip(onClick = onTemplateClick)
        StickerChip(onClick = onStickerClick)
        Spacer(modifier = Modifier.weight(weight = 1f))
        ScoopNextButton(onClick = onNextClick)
    }
}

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
                bottom = maxOf(a = navigationBarInset, b = ScoopSpacing.spacing40),
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ScoopPrimaryActionButton(
            text = "사진 저장",
            onClick = onSavePhotoClick,
            size = ScoopActionButtonSize.Medium,
        )
        Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing12))
        ScoopSecondaryActionButton(text = "인스타그램 스토리로 공유", onClick = onInstagramShareClick)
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
        onStickerTabClick = {},
        onStickerSelect = { _, _ -> },
        onAddStickerClick = {},
        onTemplateMoodClick = {},
        onTemplateSelect = {},
        onOverflowWarningDismiss = {},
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
        onStickerTabClick = {},
        onStickerSelect = { _, _ -> },
        onAddStickerClick = {},
        onTemplateMoodClick = {},
        onTemplateSelect = {},
        onOverflowWarningDismiss = {},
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
        onStickerTabClick = {},
        onStickerSelect = { _, _ -> },
        onAddStickerClick = {},
        onTemplateMoodClick = {},
        onTemplateSelect = {},
        onOverflowWarningDismiss = {},
        stickerCallbacks = StickerLayerCallbacks.None,
    )
}
