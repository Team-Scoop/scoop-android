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
            newState = currentState.copy(selectedTab = event.tab),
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

        is ArchiveEvent.SavedStickersLoaded -> ReducerResult(
            newState = currentState.copy(savedStickers = event.stickers),
        )

        is ArchiveEvent.MyStickersChanged -> ReducerResult(
            newState = currentState.copy(myStickers = event.stickers),
        )

        is ArchiveEvent.TemplatesLoaded -> ReducerResult(
            newState = currentState.copy(templates = event.templates),
        )
    }
    private fun ArchiveSortOrder.next(): ArchiveSortOrder =
        ArchiveSortOrder.entries[(ordinal + 1) % ArchiveSortOrder.entries.size]
}
