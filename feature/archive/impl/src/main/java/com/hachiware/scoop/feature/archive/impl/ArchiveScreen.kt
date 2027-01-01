package com.hachiware.scoop.feature.archive.impl

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.effect.ScoopBlur
import com.hachiware.scoop.core.designsystem.size.ScoopSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.ui.transition.BrandTopBarSharedKey
import com.hachiware.scoop.core.ui.transition.myStickerSharedKey
import com.hachiware.scoop.core.ui.transition.navSharedElement
import com.hachiware.scoop.domain.sticker.model.Usage
import com.hachiware.scoop.domain.template.model.ArchivedTemplateSticker
import com.hachiware.scoop.feature.archive.impl.component.ArchiveBottomDim
import com.hachiware.scoop.feature.archive.impl.component.ArchiveDeleteBar
import com.hachiware.scoop.feature.archive.impl.component.ArchiveDeleteConfirmSheet
import com.hachiware.scoop.feature.archive.impl.component.ArchiveDeletedToast
import com.hachiware.scoop.feature.archive.impl.component.ArchiveListHeader
import com.hachiware.scoop.feature.archive.impl.component.ArchiveSelectAllToggle
import com.hachiware.scoop.feature.archive.impl.component.ArchiveSelectionFadeMillis
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerFilterChips
import com.hachiware.scoop.feature.archive.impl.component.ArchiveSortSheet
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerGrid
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerItem
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerLoadFailedToast
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerPreviewSheet
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTabRow
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTemplateCount
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTemplateDetail
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTemplateGrid
import com.hachiware.scoop.feature.archive.impl.component.ArchiveTopBar
import com.hachiware.scoop.feature.archive.impl.component.CreateStickerButton
import com.hachiware.scoop.feature.archive.impl.component.TemplateDetailTransitionMillis
import com.hachiware.scoop.feature.archive.impl.component.sortLabel
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveEvent
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveList
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveStickerFilter
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveStickerUse
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveTab
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveUiState
import kotlinx.coroutines.delay
import java.io.File

/** 삭제 토스트가 내려가기 시작한 뒤 만들기 버튼이 나타나기까지의 시간. 토스트가 사라지는 약 300ms를 포함한다. */
private const val CreateButtonReturnDelayMillis = 500L

/** 나만의 스티커 목록으로 바꾼 뒤 만들기 버튼이 나타나기까지의 시간. 목록이 다 바뀐 다음에 나타나게 한다. */
private const val CreateButtonEnterDelayMillis = ArchiveSelectionFadeMillis.toLong()

/** 머리줄 왼쪽에 놓는 내용의 종류. */
private enum class HeaderLeading { StickerFilter, TemplateCount, SelectAll }

private val ArchiveUiState.headerLeading: HeaderLeading
    get() = when {
        isSelectionMode -> HeaderLeading.SelectAll
        selectedTab == ArchiveTab.Sticker -> HeaderLeading.StickerFilter
        else -> HeaderLeading.TemplateCount
    }

/** 보관함 탭 화면을 그린다. */
@Composable
internal fun ArchiveScreen(
    uiState: ArchiveUiState,
    sendEvent: (ArchiveEvent) -> Unit,
    onStickerCopyClick: (sticker: ArchiveStickerItem, usage: Usage) -> Unit,
    topBarTitleProgress: () -> Float = { 1f },
) {
    // 탭이나 필터를 오가도 각 목록의 스크롤 위치를 지킨다.
    val savedStickerGridState = rememberLazyGridState()
    val myStickerGridState = rememberLazyGridState()
    val templateGridState = rememberLazyGridState()

    // 횟수가 늘어 자리가 바뀔 때는 보던 항목을 따라가지 않고 스크롤 위치를 지킨다. 맨 위로 온 항목이 화면 위로 숨지 않게 한다.
    KeepScrollOnChange(state = savedStickerGridState, key = uiState.usageCounts.catalogStickers)
    KeepScrollOnChange(state = myStickerGridState, key = uiState.usageCounts.myStickers)
    KeepScrollOnChange(state = templateGridState, key = uiState.usageCounts.templates)

    // 순서가 바뀌거나 새 스티커가 들어오면 보던 항목을 따라가지 않고 맨 앞을 보여 준다.
    ScrollToTopOnChange(state = savedStickerGridState, key = uiState.shownSavedStickersOrder)
    val myStickerOrderKey = remember(key1 = uiState.stickerSortOrder, key2 = uiState.addedStickerKey) {
        uiState.stickerSortOrder to uiState.addedStickerKey
    }
    ScrollToTopOnChange(state = myStickerGridState, key = myStickerOrderKey)
    ScrollToTopOnChange(state = templateGridState, key = uiState.shownTemplatesOrder)

    val shownSavedStickers = uiState.shownSavedStickers
    val shownMyStickers = uiState.shownMyStickers
    // 내용이 같으면 같은 목록을 넘겨, 다른 상태가 바뀔 때 템플릿 목록이 다시 구성되지 않게 한다.
    val shownTemplates = uiState.shownTemplates.let { templates ->
        remember(key1 = templates) { templates }
    }
    val savedStickerItems = remember(key1 = shownSavedStickers) {
        shownSavedStickers.map { sticker ->
            ArchiveStickerItem(
                key = sticker.id.toString(),
                imageModel = sticker.imageUrl,
                contentDescription = sticker.name,
                name = sticker.name,
            )
        }
    }
    val myStickerItems = remember(key1 = shownMyStickers) {
        shownMyStickers.map { sticker ->
            ArchiveStickerItem(
                key = sticker.id,
                imageModel = File(sticker.imagePath),
                contentDescription = "나만의 스티커",
                aspectRatio = sticker.width.toFloat() / sticker.height,
                sharedKey = myStickerSharedKey(stickerId = sticker.id),
            )
        }
    }

    val isDeletedToastVisible = uiState.pendingDeletion != null
    val isDeletedToastCleared = rememberHeldFor(
        condition = !isDeletedToastVisible,
        durationMillis = CreateButtonReturnDelayMillis,
    )
    val isMyStickerListSettled = rememberHeldFor(
        condition = uiState.visibleList == ArchiveList.MySticker,
        durationMillis = CreateButtonEnterDelayMillis,
    )

    val openTemplate = uiState.openTemplate
    val backgroundBlurProgress = animateFloatAsState(
        targetValue = if (openTemplate != null) 1f else 0f,
        animationSpec = tween(durationMillis = TemplateDetailTransitionMillis),
        label = "ArchiveBackgroundBlurProgress",
    )

    SharedTransitionLayout {
        Scaffold(
            modifier = Modifier
                .graphicsLayer {
                    val radius = ScoopBlur.blur60.toPx() * backgroundBlurProgress.value
                    renderEffect = if (radius > 0f) {
                        BlurEffect(
                            radiusX = radius,
                            radiusY = radius,
                            edgeTreatment = TileMode.Clamp
                        )
                    } else {
                        null
                    }
                }
                // 상세가 덮은 목록을 화면 읽기 기능이 읽지 않게 한다.
                .then(other = if (openTemplate != null) Modifier.clearAndSetSemantics {} else Modifier),
            topBar = {
                ArchiveTopBar(
                    modifier = Modifier.navSharedElement(key = BrandTopBarSharedKey),
                    titleProgress = topBarTitleProgress,
                    actionText = if (uiState.isSelectionMode) "취소" else null,
                    onActionClick = { sendEvent(ArchiveEvent.SelectionCancelled) },
                )
            },
            containerColor = ScoopColors.bgBase,
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues = innerPadding),
                ) {
                    ArchiveTabRow(
                        selectedTab = uiState.selectedTab,
                        onTabClick = { tab -> sendEvent(ArchiveEvent.TabClicked(tab = tab)) },
                    )

                    VerticalSpacer(height = ScoopSpacing.spacing16)

                    // 정렬 버튼이 탭 전환에 함께 흐려지지 않도록 머리줄은 전환 밖에 둔다.
                    ArchiveListHeader(
                        sortLabel = sortLabel(list = uiState.visibleList, sortOrder = uiState.sortOrder),
                        onSortClick = { sendEvent(ArchiveEvent.SortClicked) },
                    ) {
                        AnimatedContent(
                            targetState = uiState.headerLeading,
                            // 줄 안에서 크기까지 움직이지 않고 내용만 바뀌게 한다.
                            transitionSpec = {
                                val spec = tween<Float>(durationMillis = ArchiveSelectionFadeMillis)
                                (fadeIn(animationSpec = spec) togetherWith fadeOut(animationSpec = spec)) using null
                            },
                            contentAlignment = Alignment.CenterStart,
                            label = "ArchiveListHeaderLeading",
                        ) { leading ->
                            when (leading) {
                                HeaderLeading.SelectAll -> ArchiveSelectAllToggle(
                                    selectedCount = uiState.selectedKeys.size,
                                    isAllSelected = uiState.isAllSelected,
                                    onClick = { sendEvent(ArchiveEvent.SelectAllClicked) },
                                )

                                HeaderLeading.StickerFilter -> ArchiveStickerFilterChips(
                                    selectedFilter = uiState.stickerFilter,
                                    onFilterClick = { filter ->
                                        sendEvent(ArchiveEvent.StickerFilterClicked(filter = filter))
                                    },
                                )

                                HeaderLeading.TemplateCount -> ArchiveTemplateCount(
                                    templateCount = shownTemplates.size,
                                )
                            }
                        }
                    }

                    // 스크롤해도 목록이 머리줄에 붙지 않도록 여백을 목록 밖에 둔다.
                    VerticalSpacer(height = ScoopSpacing.spacing12)

                    AnimatedContent(
                        targetState = uiState.visibleList,
                        modifier = Modifier.weight(weight = 1f),
                        transitionSpec = {
                            if (initialState == ArchiveList.Template || targetState == ArchiveList.Template) {
                                fadeIn() togetherWith fadeOut()
                            } else {
                                // 스티커 필터를 바꿀 때는 칩의 움직임에 맞춰 짧게 바꾼다.
                                val spec = tween<Float>(durationMillis = ArchiveSelectionFadeMillis)
                                fadeIn(animationSpec = spec) togetherWith fadeOut(animationSpec = spec)
                            }
                        },
                        label = "ArchiveListContent",
                    ) { list ->
                        when (list) {
                            ArchiveList.SavedSticker -> ArchiveStickerGrid(
                                stickers = savedStickerItems,
                                isSelectionMode = uiState.isSelectionMode,
                                selectedKeys = uiState.selectedKeys,
                                orderKey = uiState.shownSavedStickersOrder,
                                onStickerClick = { key ->
                                    sendEvent(ArchiveEvent.ItemClicked(list = list, key = key))
                                },
                                onStickerLongClick = { key ->
                                    sendEvent(ArchiveEvent.ItemLongClicked(list = list, key = key))
                                },
                                state = savedStickerGridState,
                            )

                            ArchiveList.MySticker -> ArchiveStickerGrid(
                                stickers = myStickerItems,
                                isSelectionMode = uiState.isSelectionMode,
                                selectedKeys = uiState.selectedKeys,
                                orderKey = myStickerOrderKey,
                                onStickerClick = { key ->
                                    sendEvent(ArchiveEvent.ItemClicked(list = list, key = key))
                                },
                                onStickerLongClick = { key ->
                                    sendEvent(ArchiveEvent.ItemLongClicked(list = list, key = key))
                                },
                                state = myStickerGridState,
                                extraBottomPadding = ScoopSize.buttonMd,
                            )

                            ArchiveList.Template -> ArchiveTemplateGrid(
                                templates = shownTemplates,
                                openTemplateKey = uiState.openTemplateKey,
                                isSelectionMode = uiState.isSelectionMode,
                                selectedKeys = uiState.selectedKeys,
                                orderKey = uiState.shownTemplatesOrder,
                                onTemplateClick = { key ->
                                    sendEvent(ArchiveEvent.ItemClicked(list = list, key = key))
                                },
                                onTemplateLongClick = { key ->
                                    sendEvent(ArchiveEvent.ItemLongClicked(list = list, key = key))
                                },
                                state = templateGridState,
                            )
                        }
                    }
                }

                ArchiveBottomDim(
                    isBottomBarVisible = uiState.isBottomBarVisible,
                    bottomInset = innerPadding.calculateBottomPadding(),
                    modifier = Modifier.align(alignment = Alignment.BottomCenter),
                )

                val layoutDirection = LocalLayoutDirection.current
                val horizontalInsets = PaddingValues(
                    start = innerPadding.calculateStartPadding(layoutDirection = layoutDirection),
                    end = innerPadding.calculateEndPadding(layoutDirection = layoutDirection),
                )
                CreateStickerButton(
                    visible = uiState.isCreateButtonVisible &&
                            isDeletedToastCleared.value &&
                            isMyStickerListSettled.value,
                    onClick = { sendEvent(ArchiveEvent.CreateStickerClicked) },
                    modifier = Modifier
                        .align(alignment = Alignment.BottomEnd)
                        .padding(paddingValues = horizontalInsets)
                        .padding(
                            end = ScoopLayout.screenPadding,
                            bottom = innerPadding.calculateBottomPadding() +
                                    ScoopBottomBarDefaults.ReservedBottomSpace + ScoopSpacing.spacing16,
                        ),
                )

                ArchiveDeletedToast(
                    visible = isDeletedToastVisible,
                    onUndoClick = { sendEvent(ArchiveEvent.DeleteUndone) },
                    modifier = Modifier
                        .align(alignment = Alignment.BottomCenter)
                        .padding(paddingValues = horizontalInsets)
                        .padding(bottom = innerPadding.calculateBottomPadding()),
                )

                // 미리보기나 상세가 열려 있으면 그 안에서 안내한다. 프로세스가 다시 만들어지면 둘 다 닫혀 있다.
                ArchiveStickerLoadFailedToast(
                    visible = uiState.stickerUse == ArchiveStickerUse.Failed &&
                            uiState.previewKey == null &&
                            uiState.openTemplateKey == null,
                    modifier = Modifier
                        .align(alignment = Alignment.BottomCenter)
                        .padding(paddingValues = horizontalInsets)
                        .padding(horizontal = ScoopLayout.screenPadding)
                        .padding(
                            bottom = innerPadding.calculateBottomPadding() +
                                    ScoopBottomBarDefaults.ReservedBottomSpace + ScoopSpacing.spacing16,
                        ),
                )

                ArchiveDeleteBar(
                    visible = uiState.isSelectionMode && uiState.selectedKeys.isNotEmpty(),
                    // 삭제하고 내려가는 동안에는 '0개'로 비활성화되지 않고 누를 때의 모습을 유지한다.
                    selectedCount = if (uiState.lastDeletedCount > 0) {
                        uiState.lastDeletedCount
                    } else {
                        uiState.selectedKeys.size
                    },
                    actionText = if (uiState.visibleList == ArchiveList.SavedSticker) "빼기" else "삭제하기",
                    onDeleteClick = { sendEvent(ArchiveEvent.DeleteClicked) },
                    modifier = Modifier.align(alignment = Alignment.BottomCenter),
                )
            }
        }

        ArchiveTemplateDetail(
            template = openTemplate,
            stickersOf = { template -> uiState.templateStickers[template.id.toString()] },
            canUseStickers = uiState.canUseStickers,
            isStickerLoadFailed = uiState.stickerUse == ArchiveStickerUse.Failed,
            onCloseClick = { sendEvent(ArchiveEvent.TemplateDetailClosed) },
            onUseClick = { templateId, stickers ->
                sendEvent(templateUseClicked(templateId = templateId, stickers = stickers))
            },
        )
    }

    val previewSticker = uiState.previewKey?.let { previewKey ->
        when (uiState.stickerFilter) {
            ArchiveStickerFilter.Saved -> savedStickerItems
            ArchiveStickerFilter.Mine -> myStickerItems
        }.firstOrNull { sticker -> sticker.key == previewKey }
    }
    if (previewSticker != null) {
        val previewUsage = when (uiState.stickerFilter) {
            ArchiveStickerFilter.Saved -> Usage.CatalogSticker(stickerId = previewSticker.key.toLong())
            ArchiveStickerFilter.Mine -> Usage.MySticker(stickerId = previewSticker.key)
        }
        ArchiveStickerPreviewSheet(
            name = previewSticker.name,
            isStickerCopied = uiState.isStickerCopied,
            canUseSticker = uiState.canUseStickers,
            isStickerLoadFailed = uiState.stickerUse == ArchiveStickerUse.Failed,
            onCopyClick = { onStickerCopyClick(previewSticker, previewUsage) },
            onUseClick = {
                sendEvent(
                    ArchiveEvent.StickerUseClicked(
                        stickers = listOf(element = previewSticker),
                        usage = previewUsage,
                    ),
                )
            },
            onDismissRequest = { sendEvent(ArchiveEvent.PreviewDismissed) },
        ) { modifier ->
            AsyncImage(
                model = previewSticker.imageModel,
                contentDescription = previewSticker.contentDescription,
                modifier = modifier,
            )
        }
    }

    if (uiState.isSortSheetVisible) {
        ArchiveSortSheet(
            selectedOrder = uiState.sortOrder,
            labelOf = { sortOrder -> sortLabel(list = uiState.visibleList, sortOrder = sortOrder) },
            onOrderClick = { sortOrder ->
                sendEvent(ArchiveEvent.SortOrderChanged(sortOrder = sortOrder))
            },
            onDismissRequest = { sendEvent(ArchiveEvent.SortDismissed) },
        )
    }

    if (uiState.isDeleteConfirmVisible) {
        ArchiveDeleteConfirmSheet(
            stickerCount = uiState.selectedKeys.size,
            onConfirmClick = { sendEvent(ArchiveEvent.DeleteConfirmed) },
            onDismissRequest = { sendEvent(ArchiveEvent.DeleteDismissed) },
        )
    }
}

/** 템플릿에 적용된 스티커를 모두 편집기에 넘기도록 요청한다. */
private fun templateUseClicked(templateId: Long, stickers: List<ArchivedTemplateSticker>): ArchiveEvent =
    ArchiveEvent.StickerUseClicked(
        stickers = stickers.map { sticker ->
            ArchiveStickerItem(
                key = "template_sticker_${sticker.id}",
                imageModel = sticker.imageUrl,
                contentDescription = sticker.name,
            )
        },
        usage = Usage.Template(
            templateId = templateId,
            stickerIds = stickers.map { sticker -> sticker.id }.toSet(),
        ),
    )

/** [key]가 바뀐 바로 그 프레임에 맨 위로 올린다. 화면에 다시 들어올 때는 보던 위치를 지킨다. */
@Composable
private fun ScrollToTopOnChange(state: LazyGridState, key: Any) {
    var appliedKey by remember { mutableStateOf(value = key) }
    SideEffect {
        if (appliedKey != key) {
            appliedKey = key
            state.requestScrollToItem(index = 0)
        }
    }
}

/** [key]가 바뀐 바로 그 프레임에 지금 스크롤 위치를 다시 요청해, 첫 항목이 옮겨 가도 따라가지 않게 한다. */
@Composable
private fun KeepScrollOnChange(state: LazyGridState, key: Any) {
    var appliedKey by remember { mutableStateOf(value = key) }
    SideEffect {
        if (appliedKey != key) {
            appliedKey = key
            state.requestScrollToItem(
                index = state.firstVisibleItemIndex,
                scrollOffset = state.firstVisibleItemScrollOffset,
            )
        }
    }
}

/** [condition]이 참이 되고 [durationMillis] 동안 이어졌는지 여부. 화면에 놓일 때 이미 참이면 기다리지 않는다. */
@Composable
private fun rememberHeldFor(condition: Boolean, durationMillis: Long): State<Boolean> {
    val isHeld = remember { mutableStateOf(value = condition) }
    LaunchedEffect(key1 = condition) {
        if (!condition) {
            isHeld.value = false
        } else if (!isHeld.value) {
            delay(timeMillis = durationMillis)
            isHeld.value = true
        }
    }
    return isHeld
}

@Preview(name = "ArchiveScreen")
@Composable
private fun ArchiveScreenPreview() {
    ArchiveScreen(uiState = ArchiveUiState(), sendEvent = {}, onStickerCopyClick = { _, _ -> })
}
