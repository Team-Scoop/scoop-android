package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

/** 보관함 화면의 상태 전이를 계산한다. */
internal class ArchiveReducer : Reducer<ArchiveUiState, ArchiveEvent, ArchiveSideEffect> {
    override fun reduce(
        currentState: ArchiveUiState,
        event: ArchiveEvent,
    ): ReducerResult<ArchiveUiState, ArchiveSideEffect> = when (event) {
        is ArchiveEvent.TabClicked -> ReducerResult(
            // 선택은 보이는 목록에만 유효하므로 다른 탭으로 가면 선택 모드를 끝낸다.
            newState = if (event.tab == currentState.selectedTab) {
                currentState
            } else {
                currentState.copy(selectedTab = event.tab, isSelectionMode = false, selectedKeys = emptySet())
            },
        )

        is ArchiveEvent.StickerFilterClicked -> ReducerResult(
            newState = currentState.copy(stickerFilter = event.filter),
        )

        // 지금은 정렬 시트 없이 누를 때마다 기준만 순환한다. 정렬 기준은 탭마다 따로 기억한다.
        ArchiveEvent.SortClicked -> ReducerResult(
            newState = when (currentState.selectedTab) {
                ArchiveTab.Sticker -> currentState.copy(stickerSortOrder = currentState.stickerSortOrder.next())
                ArchiveTab.Template -> currentState.copy(templateSortOrder = currentState.templateSortOrder.next())
            },
        )

        // 선택 모드에서는 선택을 바꾸고, 평소에는 스티커는 미리보기를, 템플릿은 상세를 연다.
        is ArchiveEvent.ItemClicked -> ReducerResult(
            newState = when {
                event.list != currentState.visibleList -> currentState
                currentState.isSelectionMode -> currentState.toggleSelection(key = event.key)
                event.list == ArchiveList.Template -> currentState.copy(openTemplateKey = event.key)
                else -> currentState.copy(previewKey = event.key)
            },
        )

        ArchiveEvent.PreviewDismissed -> ReducerResult(
            newState = currentState.copy(previewKey = null).cancelStickerPreparation(),
        )

        ArchiveEvent.TemplateDetailClosed -> ReducerResult(
            newState = currentState.copy(openTemplateKey = null).cancelStickerPreparation(),
        )

        is ArchiveEvent.StickerUseClicked -> ReducerResult(
            newState = if (currentState.canUseStickers) {
                currentState.copy(stickerUse = ArchiveStickerUse.Preparing(stickers = event.stickers))
            } else {
                currentState
            },
        )

        ArchiveEvent.StickersPrepared -> ReducerResult(
            newState = currentState.copy(stickerUse = ArchiveStickerUse.PickingPhoto),
        )

        ArchiveEvent.StickerPreparationFailed -> ReducerResult(
            newState = currentState.copy(stickerUse = ArchiveStickerUse.Failed),
        )

        ArchiveEvent.StickerFailureExpired -> ReducerResult(
            newState = if (currentState.stickerUse == ArchiveStickerUse.Failed) {
                currentState.copy(stickerUse = ArchiveStickerUse.Idle)
            } else {
                currentState
            },
        )

        ArchiveEvent.PhotoPickerClosed -> ReducerResult(
            newState = currentState.copy(stickerUse = ArchiveStickerUse.Idle),
        )

        // 길게 누르면 선택 모드로 들어가며 그 항목이 선택된다.
        is ArchiveEvent.ItemLongClicked -> ReducerResult(
            newState = if (event.list == currentState.visibleList) {
                currentState.toggleSelection(key = event.key)
                    .copy(isSelectionMode = true, lastDeletedCount = 0)
            } else {
                currentState
            },
        )

        ArchiveEvent.SelectAllClicked -> ReducerResult(
            newState = currentState.copy(
                selectedKeys = if (currentState.isAllSelected) emptySet() else currentState.visibleKeys.toSet(),
            ),
        )

        ArchiveEvent.SelectionCancelled -> ReducerResult(newState = currentState.exitSelectionMode())

        ArchiveEvent.DeleteClicked -> ReducerResult(
            newState = currentState.copy(isDeleteConfirmVisible = currentState.selectedKeys.isNotEmpty()),
        )

        ArchiveEvent.DeleteDismissed -> ReducerResult(
            newState = currentState.copy(isDeleteConfirmVisible = false),
        )

        is ArchiveEvent.DeleteConfirmed -> ReducerResult(
            newState = currentState.delete(deletionId = event.deletionId),
        )

        ArchiveEvent.DeleteUndone -> ReducerResult(
            newState = currentState.copy(pendingDeletion = null),
        )

        is ArchiveEvent.DeletionExpired -> ReducerResult(
            newState = if (currentState.pendingDeletion?.id == event.deletionId) {
                currentState.commitPendingDeletion()
            } else {
                currentState
            },
        )

        is ArchiveEvent.SavedStickersLoaded -> ReducerResult(
            newState = currentState.copy(savedStickers = event.stickers),
        )

        is ArchiveEvent.MyStickersChanged -> ReducerResult(
            newState = currentState.copy(myStickers = event.stickers),
        )

        is ArchiveEvent.TemplatesLoaded -> ReducerResult(
            newState = currentState.copy(templates = event.templates),
        )

        is ArchiveEvent.TemplateStickersLoaded -> ReducerResult(
            newState = currentState.copy(
                templateStickers = currentState.templateStickers + (event.templateKey to event.stickers),
            ),
        )
    }

    // 미리보기나 상세를 닫으면 준비를 그만둔다. 이미 연 사진 선택기는 결과가 올 때까지 기다린다.
    private fun ArchiveUiState.cancelStickerPreparation(): ArchiveUiState =
        if (stickerUse == ArchiveStickerUse.PickingPhoto) this else copy(stickerUse = ArchiveStickerUse.Idle)

    private fun ArchiveUiState.exitSelectionMode(): ArchiveUiState = copy(
        isSelectionMode = false,
        selectedKeys = emptySet(),
        isDeleteConfirmVisible = false,
    )

    // 실행 취소는 마지막 삭제만 할 수 있으므로 앞선 삭제는 여기서 확정한다.
    private fun ArchiveUiState.delete(deletionId: Int): ArchiveUiState {
        if (selectedKeys.isEmpty()) return exitSelectionMode()
        return commitPendingDeletion()
            .copy(
                pendingDeletion = ArchiveDeletion(id = deletionId, list = visibleList, keys = selectedKeys),
                lastDeletedCount = selectedKeys.size,
            )
            .exitSelectionMode()
    }

    private fun ArchiveUiState.commitPendingDeletion(): ArchiveUiState {
        val deletion = pendingDeletion ?: return this
        val keys = removedKeys[deletion.list].orEmpty() + deletion.keys
        return copy(
            pendingDeletion = null,
            removedKeys = removedKeys + (deletion.list to keys),
        )
    }

    private fun ArchiveUiState.toggleSelection(key: String): ArchiveUiState =
        copy(selectedKeys = if (key in selectedKeys) selectedKeys - key else selectedKeys + key)

    private fun ArchiveSortOrder.next(): ArchiveSortOrder =
        ArchiveSortOrder.entries[(ordinal + 1) % ArchiveSortOrder.entries.size]
}
