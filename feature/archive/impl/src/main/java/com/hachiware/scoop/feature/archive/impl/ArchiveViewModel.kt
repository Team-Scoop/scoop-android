package com.hachiware.scoop.feature.archive.impl

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.sticker.usecase.GetSavedStickersUseCase
import com.hachiware.scoop.domain.sticker.usecase.ObserveMyStickersUseCase
import com.hachiware.scoop.domain.template.usecase.GetArchivedTemplatesUseCase
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveEvent
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveReducer
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveSideEffect
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveStickerFilter
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveTab
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** 보관함 화면의 상태를 관리한다. */
@HiltViewModel
internal class ArchiveViewModel @Inject constructor(
    getSavedStickers: GetSavedStickersUseCase,
    observeMyStickers: ObserveMyStickersUseCase,
    getArchivedTemplates: GetArchivedTemplatesUseCase,
) : BaseViewModel<ArchiveUiState, ArchiveEvent, ArchiveSideEffect>(
    initialState = ArchiveUiState(),
    reducer = ArchiveReducer(),
) {
    init {
        viewModelScope.launch {
            sendEvent(event = ArchiveEvent.SavedStickersLoaded(stickers = getSavedStickers()))
        }
        viewModelScope.launch {
            observeMyStickers().collect { stickers ->
                sendEvent(event = ArchiveEvent.MyStickersChanged(stickers = stickers))
            }
        }
        viewModelScope.launch {
            sendEvent(event = ArchiveEvent.TemplatesLoaded(templates = getArchivedTemplates()))
        }
    }

    fun onTabClick(tab: ArchiveTab) {
        sendEvent(event = ArchiveEvent.TabClicked(tab = tab))
    }

    fun onStickerFilterClick(filter: ArchiveStickerFilter) {
        sendEvent(event = ArchiveEvent.StickerFilterClicked(filter = filter))
    }

    fun onSortClick() {
        sendEvent(event = ArchiveEvent.SortClicked)
    }
}
