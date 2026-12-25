package com.hachiware.scoop.feature.archive.impl

import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveEvent
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveReducer
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveSideEffect
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveStickerFilter
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveTab
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** 보관함 화면의 상태를 관리한다. */
@HiltViewModel
internal class ArchiveViewModel @Inject constructor() :
    BaseViewModel<ArchiveUiState, ArchiveEvent, ArchiveSideEffect>(
        initialState = ArchiveUiState(),
        reducer = ArchiveReducer(),
    ) {
    fun onTabClick(tab: ArchiveTab) {
        sendEvent(event = ArchiveEvent.TabClicked(tab = tab))
    }

    fun onStickerFilterClick(filter: ArchiveStickerFilter) {
        sendEvent(event = ArchiveEvent.StickerFilterClicked(filter = filter))
    }
}
