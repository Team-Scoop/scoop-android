package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult
import com.hachiware.scoop.domain.archive.model.ArchiveSortOrder
import com.hachiware.scoop.domain.sticker.model.MySticker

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
                currentState.copy(
                    selectedTab = event.tab,
                    isSelectionMode = false,
                    selectedKeys = emptySet()
                )
            },
        )

        // 선택은 보이는 목록에만 유효하므로, 선택 모드로 바뀌며 사라지는 칩에서 늦게 온 클릭은 무시한다.
        is ArchiveEvent.StickerFilterClicked -> ReducerResult(
            newState = if (currentState.isSelectionMode) {
                currentState
            } else {
                currentState.copy(stickerFilter = event.filter)
            },
        )

        ArchiveEvent.SortClicked -> ReducerResult(
            newState = currentState.copy(isSortSheetVisible = true),
        )

        ArchiveEvent.SortDismissed -> ReducerResult(
            newState = currentState.copy(isSortSheetVisible = false),
        )

        // 정렬 기준은 탭마다 따로 기억한다.
        is ArchiveEvent.SortOrderChanged -> ReducerResult(
            newState = when (currentState.selectedTab) {
                ArchiveTab.Sticker -> currentState.copy(stickerSortOrder = event.sortOrder)
                ArchiveTab.Template -> currentState.copy(templateSortOrder = event.sortOrder)
            }.copy(isSortSheetVisible = false),
            sideEffects = listOf(
                element = ArchiveSideEffect.SaveSortOrder(
                    tab = currentState.selectedTab,
                    sortOrder = event.sortOrder,
                ),
            ),
        )

        is ArchiveEvent.SortOrdersLoaded -> ReducerResult(
            newState = currentState.copy(
                stickerSortOrder = event.sortOrders.sticker,
                templateSortOrder = event.sortOrders.template,
            ),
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
            newState = currentState.dismissPreview(),
        )

        ArchiveEvent.TemplateDetailClosed -> ReducerResult(
            newState = currentState.closeTemplateDetail(),
        )

        // 복사가 끝나기 전에 시트를 닫았으면 다음에 연 시트에 안내가 뜨지 않게 한다.
        ArchiveEvent.StickerCopied -> ReducerResult(
            newState = currentState.copy(isStickerCopied = currentState.previewKey != null),
            sideEffects = listOf(element = ArchiveSideEffect.ScheduleCopiedToastExpiry),
        )

        ArchiveEvent.StickerCopiedToastExpired -> ReducerResult(
            newState = currentState.copy(isStickerCopied = false),
        )

        is ArchiveEvent.StickerUseClicked -> ReducerResult(
            newState = if (currentState.canUseStickers) {
                currentState.copy(stickerUse = ArchiveStickerUse.Preparing(stickers = event.stickers, usage = event.usage))
            } else {
                currentState
            },
        )

        // 사진 선택기가 겹쳐 열리지 않도록 꾸미기와 같은 진행 상태를 쓴다.
        ArchiveEvent.CreateStickerClicked -> if (currentState.isCreateButtonVisible && currentState.canUseStickers) {
            ReducerResult(
                newState = currentState.copy(stickerUse = ArchiveStickerUse.PickingPhoto),
                sideEffects = listOf(element = ArchiveSideEffect.LaunchStickerPhotoPicker),
            )
        } else {
            ReducerResult(newState = currentState)
        }

        ArchiveEvent.StickersPrepared -> ReducerResult(
            newState = currentState.copy(stickerUse = ArchiveStickerUse.PickingPhoto),
        )

        ArchiveEvent.StickerPreparationFailed -> ReducerResult(
            newState = currentState.copy(stickerUse = ArchiveStickerUse.Failed),
            sideEffects = listOf(element = ArchiveSideEffect.ScheduleStickerFailureExpiry),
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

        // 선택 모드가 끝나며 사라지는 버튼에서 늦게 온 클릭은 무시한다.
        ArchiveEvent.SelectAllClicked -> ReducerResult(
            newState = when {
                !currentState.isSelectionMode -> currentState
                currentState.isAllSelected -> currentState.copy(selectedKeys = emptySet())
                else -> currentState.copy(selectedKeys = currentState.visibleKeys.toSet())
            },
        )

        ArchiveEvent.SelectionCancelled -> ReducerResult(newState = currentState.exitSelectionMode())

        ArchiveEvent.DeleteClicked -> when {
            currentState.selectedKeys.isEmpty() -> ReducerResult(newState = currentState)
            currentState.needsDeleteConfirm -> ReducerResult(
                newState = currentState.copy(isDeleteConfirmVisible = true),
            )
            else -> currentState.removeWithUndo()
        }

        ArchiveEvent.DeleteDismissed -> ReducerResult(
            newState = currentState.copy(isDeleteConfirmVisible = false),
        )

        // 확인 시트가 닫히며 늦게 온 클릭으로 다시 지우지 않는다.
        ArchiveEvent.DeleteConfirmed -> if (currentState.isDeleteConfirmVisible) {
            val keys = currentState.selectedKeys
            ReducerResult(
                newState = currentState
                    .withRemovedKeys(list = ArchiveList.MySticker, keys = keys)
                    .copy(lastDeletedCount = keys.size)
                    .exitSelectionMode(),
                sideEffects = listOf(element = ArchiveSideEffect.DeleteMyStickers(keys = keys)),
            )
        } else {
            ReducerResult(newState = currentState)
        }

        // 다른 화면에서 다시 보관하면 보이도록, 서버에서 뺀 항목은 숨기는 대신 목록에서 없앤다.
        is ArchiveEvent.DeletionSynced -> ReducerResult(
            newState = when (event.list) {
                ArchiveList.SavedSticker -> currentState.copy(
                    savedStickers = currentState.savedStickers.filterNot { it.id.toString() in event.keys },
                    savedStickersRevision = currentState.savedStickersRevision + 1,
                )
                ArchiveList.Template -> currentState.copy(
                    templates = currentState.templates.filterNot { it.id.toString() in event.keys },
                    templatesRevision = currentState.templatesRevision + 1,
                )
                ArchiveList.MySticker -> currentState
            }.withoutRemovedKeys(list = event.list, keys = event.keys),
        )

        // 지우지 못한 항목은 목록에 다시 보여 준다.
        is ArchiveEvent.DeletionFailed -> ReducerResult(
            newState = currentState.withoutRemovedKeys(list = event.list, keys = event.keys),
        )

        ArchiveEvent.DeleteUndone -> ReducerResult(
            newState = currentState.copy(pendingDeletion = null),
        )

        // 먼저 실행 취소했으면 남은 삭제가 없어 보관함에서 빼지 않는다.
        is ArchiveEvent.DeletionExpired -> {
            val deletion = currentState.pendingDeletion?.takeIf { it.id == event.deletionId }
            if (deletion == null) {
                ReducerResult(newState = currentState)
            } else {
                ReducerResult(
                    newState = currentState.commitPendingDeletion(),
                    sideEffects = listOf(element = ArchiveSideEffect.RemoveFromArchive(deletion = deletion)),
                )
            }
        }

        is ArchiveEvent.SavedStickersLoaded -> ReducerResult(
            newState = if (event.query == currentState.savedStickersQuery) {
                currentState.copy(
                    savedStickers = event.stickers,
                    isSavedStickersLoaded = true,
                    isSavedStickersOldestFirst = event.query.oldestFirst,
                ).dropMissingItems(list = ArchiveList.SavedSticker)
            } else {
                currentState
            },
        )

        is ArchiveEvent.UsageCountsChanged -> ReducerResult(
            newState = currentState.copy(usageCounts = event.usageCounts),
        )

        is ArchiveEvent.MyStickersChanged -> ReducerResult(
            newState = currentState.withMyStickers(stickers = event.stickers),
        )

        is ArchiveEvent.TemplatesLoaded -> ReducerResult(
            newState = if (event.query == currentState.templatesQuery) {
                currentState.copy(
                    templates = event.templates,
                    isTemplatesLoaded = true,
                    isTemplatesOldestFirst = event.query.oldestFirst,
                ).dropMissingItems(list = ArchiveList.Template)
            } else {
                currentState
            },
        )

        is ArchiveEvent.TemplateStickersLoaded -> ReducerResult(
            newState = currentState.copy(
                templateStickers = currentState.templateStickers + (event.templateKey to event.stickers),
            ),
        )
    }

    // 다시 불러온 목록에 없는 항목은 선택과 미리보기, 상세에서도 뺀다.
    private fun ArchiveUiState.dropMissingItems(list: ArchiveList): ArchiveUiState {
        if (visibleList != list) return this
        val keys = visibleKeys.toSet()
        val updated = copy(selectedKeys = selectedKeys.intersect(other = keys))
        return when {
            list == ArchiveList.SavedSticker && previewKey != null && previewKey !in keys ->
                updated.dismissPreview()
            list == ArchiveList.Template && openTemplateKey != null && openTemplateKey !in keys ->
                updated.closeTemplateDetail()
            else -> updated
        }
    }

    private fun ArchiveUiState.dismissPreview(): ArchiveUiState =
        copy(previewKey = null, isStickerCopied = false).cancelStickerPreparation()

    private fun ArchiveUiState.closeTemplateDetail(): ArchiveUiState =
        copy(openTemplateKey = null).cancelStickerPreparation()

    // 보고 있던 목록에 새로 만든 스티커가 들어오면 맨 앞에 보이도록 최근 순으로 되돌린다.
    private fun ArchiveUiState.withMyStickers(stickers: List<MySticker>): ArchiveUiState {
        val knownIds = myStickers.map { sticker -> sticker.id }.toSet()
        val addedKey = stickers.firstOrNull { sticker -> sticker.id !in knownIds }?.id
        val updated = copy(myStickers = stickers)
        // 이전 목록이 비어 있으면 처음 불러온 것이거나 첫 스티커라 순서를 바꿀 필요가 없다.
        if (knownIds.isEmpty() || addedKey == null || visibleList != ArchiveList.MySticker) return updated
        return updated.copy(stickerSortOrder = ArchiveSortOrder.Recent, addedStickerKey = addedKey)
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
    private fun ArchiveUiState.removeWithUndo(): ReducerResult<ArchiveUiState, ArchiveSideEffect> {
        val deletion = ArchiveDeletion(id = lastDeletionId + 1, list = visibleList, keys = selectedKeys)
        return ReducerResult(
            newState = commitPendingDeletion()
                .copy(
                    lastDeletionId = deletion.id,
                    pendingDeletion = deletion,
                    lastDeletedCount = deletion.keys.size,
                )
                .exitSelectionMode(),
            sideEffects = listOfNotNull(
                pendingDeletion?.let { previous -> ArchiveSideEffect.RemoveFromArchive(deletion = previous) },
                ArchiveSideEffect.ScheduleRemoval(deletion = deletion),
            ),
        )
    }

    private fun ArchiveUiState.commitPendingDeletion(): ArchiveUiState {
        val deletion = pendingDeletion ?: return this
        return copy(pendingDeletion = null)
            .withRemovedKeys(list = deletion.list, keys = deletion.keys)
    }

    private fun ArchiveUiState.withRemovedKeys(list: ArchiveList, keys: Set<String>): ArchiveUiState =
        copy(removedKeys = removedKeys + (list to removedKeys[list].orEmpty() + keys))

    private fun ArchiveUiState.withoutRemovedKeys(list: ArchiveList, keys: Set<String>): ArchiveUiState =
        copy(removedKeys = removedKeys + (list to (removedKeys[list].orEmpty() - keys)))

    private fun ArchiveUiState.toggleSelection(key: String): ArchiveUiState =
        copy(selectedKeys = if (key in selectedKeys) selectedKeys - key else selectedKeys + key)
}
