package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.domain.sticker.model.MySticker
import com.hachiware.scoop.domain.sticker.model.SavedSticker
import com.hachiware.scoop.domain.template.model.ArchivedTemplate

/**
 * 보관함 화면의 UI 상태.
 *
 * @property isSelectionMode 항목을 골라 삭제하는 선택 모드인지 여부. 선택 모드에서는 바텀 바가 내려간다.
 * @property selectedKeys 선택한 항목의 키. 지금 보이는 목록의 항목만 담는다.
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
    val selectedKeys: Set<String> = emptySet(),
    val isDeleteConfirmVisible: Boolean = false,
) {
    /** 지금 고른 탭과 필터에서 보이는 항목의 키. */
    val visibleKeys: List<String>
        get() = when (selectedTab) {
            ArchiveTab.Sticker -> when (stickerFilter) {
                ArchiveStickerFilter.Saved -> savedStickers.map { sticker -> sticker.id.toString() }
                ArchiveStickerFilter.Mine -> myStickers.map { sticker -> sticker.id }
            }

            ArchiveTab.Template -> templates.map { template -> template.id.toString() }
        }

    val isAllSelected: Boolean
        get() = visibleKeys.isNotEmpty() && selectedKeys.containsAll(visibleKeys)
}
