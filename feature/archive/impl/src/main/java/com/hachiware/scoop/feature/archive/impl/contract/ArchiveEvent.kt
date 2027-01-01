package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.domain.archive.model.ArchiveSortOrder
import com.hachiware.scoop.domain.archive.model.ArchiveSortOrders
import com.hachiware.scoop.domain.sticker.model.MySticker
import com.hachiware.scoop.domain.sticker.model.SavedSticker
import com.hachiware.scoop.domain.sticker.model.Usage
import com.hachiware.scoop.domain.sticker.model.UsageCounts
import com.hachiware.scoop.domain.template.model.ArchivedTemplate
import com.hachiware.scoop.domain.template.model.ArchivedTemplateSticker
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerItem

/** 보관함 화면에서 발생하는 사용자 및 데이터 이벤트. */
internal sealed interface ArchiveEvent {
    data class TabClicked(val tab: ArchiveTab) : ArchiveEvent

    data class StickerFilterClicked(val filter: ArchiveStickerFilter) : ArchiveEvent

    data object SortClicked : ArchiveEvent

    data object SortDismissed : ArchiveEvent

    /** [tab]의 정렬 기준을 [sortOrder]로 바꿨다. */
    data class SortOrderChanged(val tab: ArchiveTab, val sortOrder: ArchiveSortOrder) : ArchiveEvent

    /** 기기에 저장해 둔 탭별 정렬 기준을 불러왔다. */
    data class SortOrdersLoaded(val sortOrders: ArchiveSortOrders) : ArchiveEvent

    /** [list]는 누른 항목이 있던 목록이다. 탭이 바뀌며 사라지는 목록에서 늦게 온 클릭을 가려낸다. */
    data class ItemClicked(val list: ArchiveList, val key: String) : ArchiveEvent

    data class ItemLongClicked(val list: ArchiveList, val key: String) : ArchiveEvent

    data object PreviewDismissed : ArchiveEvent

    data object TemplateDetailClosed : ArchiveEvent

    data object StickerCopied : ArchiveEvent

    data object StickerCopiedToastExpired : ArchiveEvent

    data class StickerUseClicked(
        val stickers: List<ArchiveStickerItem>,
        val usage: Usage,
    ) : ArchiveEvent

    data object CreateStickerClicked : ArchiveEvent

    data object StickersPrepared : ArchiveEvent

    data object StickerPreparationFailed : ArchiveEvent

    data object StickerFailureExpired : ArchiveEvent

    data object PhotoPickerClosed : ArchiveEvent

    data object SelectAllClicked : ArchiveEvent

    data object SelectionCancelled : ArchiveEvent

    /** [deletionId]는 확인 없이 바로 빼는 목록에서 실행 취소할 삭제를 구분한다. */
    data class DeleteClicked(val deletionId: Int) : ArchiveEvent

    data object DeleteDismissed : ArchiveEvent

    /** 나만의 스티커 [keys]의 영구 삭제를 확인했다. */
    data class DeleteConfirmed(val keys: Set<String>) : ArchiveEvent

    /** [list]의 [keys]를 서버의 보관함에서 뺐다. */
    data class DeletionSynced(val list: ArchiveList, val keys: Set<String>) : ArchiveEvent

    /** [list]의 [keys]를 지우지 못했다. */
    data class DeletionFailed(val list: ArchiveList, val keys: Set<String>) : ArchiveEvent

    data object DeleteUndone : ArchiveEvent

    data class DeletionExpired(val deletionId: Int) : ArchiveEvent

    data class SavedStickersLoaded(
        val stickers: List<SavedSticker>,
        val query: ArchiveListQuery,
    ) : ArchiveEvent

    data class UsageCountsChanged(val usageCounts: UsageCounts) : ArchiveEvent

    data class MyStickersChanged(val stickers: List<MySticker>) : ArchiveEvent

    data class TemplatesLoaded(
        val templates: List<ArchivedTemplate>,
        val query: ArchiveListQuery,
    ) : ArchiveEvent

    data class TemplateStickersLoaded(
        val templateKey: String,
        val stickers: List<ArchivedTemplateSticker>,
    ) : ArchiveEvent
}
