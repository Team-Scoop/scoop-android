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
    }
}
