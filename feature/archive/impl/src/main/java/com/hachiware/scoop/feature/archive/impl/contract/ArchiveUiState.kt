package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.domain.sticker.model.MySticker
import com.hachiware.scoop.domain.sticker.model.SavedSticker
import com.hachiware.scoop.domain.template.model.ArchivedTemplate

/**
 * 보관함 화면의 UI 상태.
 *
 * @property isSelectionMode 항목을 골라 삭제하는 선택 모드인지 여부. 선택 모드에서는 바텀 바가 내려간다.
 */
internal data class ArchiveUiState(
    val selectedTab: ArchiveTab = ArchiveTab.Sticker,
    val stickerFilter: ArchiveStickerFilter = ArchiveStickerFilter.Saved,
    val stickerSortOrder: ArchiveSortOrder = ArchiveSortOrder.Recent,
    val templateSortOrder: ArchiveSortOrder = ArchiveSortOrder.Recent,
    val savedStickers: List<SavedSticker> = emptyList(),
    val myStickers: List<MySticker> = emptyList(),
    val templates: List<ArchivedTemplate> = emptyList(),
    val isSelectionMode: Boolean = false,
)
