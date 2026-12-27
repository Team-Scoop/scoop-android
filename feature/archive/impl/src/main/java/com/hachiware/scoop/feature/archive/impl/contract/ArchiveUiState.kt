package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.domain.archive.model.ArchiveSortOrder
import com.hachiware.scoop.domain.sticker.model.MySticker
import com.hachiware.scoop.domain.sticker.model.SavedSticker
import com.hachiware.scoop.domain.template.model.ArchivedTemplate
import com.hachiware.scoop.domain.template.model.ArchivedTemplateSticker

/** 정렬이 같아도 삭제가 성공하면 새로 조회하고, 이전 조회의 응답은 무시한다. */
internal data class ArchiveListQuery(val oldestFirst: Boolean, val revision: Int)

/**
 * 보관함 화면의 UI 상태.
 *
 * @property savedStickers 서버가 정렬한 순서 그대로의 저장한 스티커.
 * @property isSavedStickersLoaded 저장한 스티커를 한 번이라도 불러왔는지 여부. `false`면 목록이 비어 있어도 보관한 것이 없다는 뜻이 아니다.
 * @property isSavedStickersOldestFirst [savedStickers]를 오래된 순으로 받았는지 여부. 정렬 기준을 바꿔도 새 목록이 올 때 바뀐다.
 * @property templates 서버가 정렬한 순서 그대로의 템플릿.
 * @property isTemplatesLoaded 템플릿을 한 번이라도 불러왔는지 여부.
 * @property isTemplatesOldestFirst [templates]를 오래된 순으로 받았는지 여부.
 * @property isSelectionMode 항목을 골라 삭제하는 선택 모드인지 여부. 선택 모드에서는 바텀 바가 내려간다.
 * @property previewKey 미리보기 시트에 띄운 스티커의 키. 시트가 닫혀 있으면 `null`.
 * @property isStickerCopied 미리보기 시트에 복사했다는 안내를 띄울지 여부.
 * @property openTemplateKey 상세를 연 템플릿의 키. 상세가 닫혀 있으면 `null`.
 * @property templateStickers 템플릿 키별로 불러온 적용 스티커. 닫히는 상세도 그리도록 상세를 닫아도 남겨 둔다.
 * @property stickerUse 고른 스티커로 사진을 꾸미러 가는 진행 상태.
 * @property selectedKeys 선택한 항목의 키. 지금 보이는 목록의 항목만 담는다.
 * @property pendingDeletion 목록에서는 숨겼지만 아직 실행 취소할 수 있는 삭제.
 * @property removedKeys 삭제가 확정된 항목의 키. 실행 취소 시간이 지났거나 영구 삭제를 확인한 항목이다.
 * @property addedStickerKey 보관함을 연 뒤 마지막으로 새로 만든 스티커의 키. 바뀌면 목록을 맨 위로 올린다.
 * @property lastDeletedCount 방금 삭제한 항목 수. 내려가는 삭제 버튼이 누를 때의 모습을 유지하는 데 쓴다.
 */
internal data class ArchiveUiState(
    val selectedTab: ArchiveTab = ArchiveTab.Sticker,
    val stickerFilter: ArchiveStickerFilter = ArchiveStickerFilter.Saved,
    val stickerSortOrder: ArchiveSortOrder = ArchiveSortOrder.Recent,
    val templateSortOrder: ArchiveSortOrder = ArchiveSortOrder.Recent,
    val savedStickers: List<SavedSticker> = emptyList(),
    val isSavedStickersLoaded: Boolean = false,
    val isSavedStickersOldestFirst: Boolean = false,
    val savedStickersRevision: Int = 0,
    val myStickers: List<MySticker> = emptyList(),
    val templates: List<ArchivedTemplate> = emptyList(),
    val isTemplatesLoaded: Boolean = false,
    val isTemplatesOldestFirst: Boolean = false,
    val templatesRevision: Int = 0,
    val previewKey: String? = null,
    val isStickerCopied: Boolean = false,
    val openTemplateKey: String? = null,
    val templateStickers: Map<String, List<ArchivedTemplateSticker>> = emptyMap(),
    val stickerUse: ArchiveStickerUse = ArchiveStickerUse.Idle,
    val isSelectionMode: Boolean = false,
    val selectedKeys: Set<String> = emptySet(),
    val isDeleteConfirmVisible: Boolean = false,
    val pendingDeletion: ArchiveDeletion? = null,
    val removedKeys: Map<ArchiveList, Set<String>> = emptyMap(),
    val lastDeletedCount: Int = 0,
    val addedStickerKey: String? = null,
) {
    val savedStickersQuery: ArchiveListQuery
        get() = ArchiveListQuery(oldestFirst = stickerSortOrder.isOldestFirst, revision = savedStickersRevision)

    val templatesQuery: ArchiveListQuery
        get() = ArchiveListQuery(oldestFirst = templateSortOrder.isOldestFirst, revision = templatesRevision)

    /** 바텀 바는 선택 모드와 템플릿 상세에서 내려간다. */
    val isBottomBarVisible: Boolean
        get() = !isSelectionMode && openTemplateKey == null

    /** '내 사진으로 꾸미기'를 누를 수 있는지 여부. 준비하거나 사진을 고르는 동안에는 겹쳐 시작하지 않는다. */
    val canUseStickers: Boolean
        get() = stickerUse == ArchiveStickerUse.Idle || stickerUse == ArchiveStickerUse.Failed

    /** 만들기 버튼은 나만의 스티커 목록에만 있고, 하단에 삭제 버튼이나 토스트가 뜨면 자리를 비킨다. */
    val isCreateButtonVisible: Boolean
        get() = visibleList == ArchiveList.MySticker && !isSelectionMode && pendingDeletion == null

    /** 직접 만든 스티커는 되돌릴 수 없어 확인을 거친다. 나머지는 바로 빼고 실행 취소를 제공한다. */
    val needsDeleteConfirm: Boolean
        get() = visibleList == ArchiveList.MySticker

    /** 상세를 연 템플릿. */
    val openTemplate: ArchivedTemplate?
        get() = openTemplateKey?.let { key ->
            templates.firstOrNull { template -> template.id.toString() == key }
        }

    /** 지금 고른 탭의 정렬 기준. */
    val sortOrder: ArchiveSortOrder
        get() = when (selectedTab) {
            ArchiveTab.Sticker -> stickerSortOrder
            ArchiveTab.Template -> templateSortOrder
        }

    /** 지금 고른 탭과 필터의 목록. */
    val visibleList: ArchiveList
        get() = when (selectedTab) {
            ArchiveTab.Sticker -> when (stickerFilter) {
                ArchiveStickerFilter.Saved -> ArchiveList.SavedSticker
                ArchiveStickerFilter.Mine -> ArchiveList.MySticker
            }

            ArchiveTab.Template -> ArchiveList.Template
        }

    /** 삭제한 항목을 뺀 저장한 스티커. */
    val shownSavedStickers: List<SavedSticker>
        get() {
            val hiddenKeys = hiddenKeys(list = ArchiveList.SavedSticker)
            return savedStickers.filterNot { sticker -> sticker.id.toString() in hiddenKeys }
        }

    /** 삭제한 항목을 빼고 정렬한 나만의 스티커. */
    val shownMyStickers: List<MySticker>
        get() {
            val hiddenKeys = hiddenKeys(list = ArchiveList.MySticker)
            return myStickers.filterNot { sticker -> sticker.id in hiddenKeys }
                .sortedBySavedTime(sortOrder = stickerSortOrder) { sticker -> sticker.savedAtMillis }
        }

    /** 삭제한 항목을 뺀 템플릿. */
    val shownTemplates: List<ArchivedTemplate>
        get() {
            val hiddenKeys = hiddenKeys(list = ArchiveList.Template)
            return templates.filterNot { template -> template.id.toString() in hiddenKeys }
        }

    /** 지금 고른 탭과 필터에서 보이는 항목의 키. */
    val visibleKeys: List<String>
        get() = when (visibleList) {
            ArchiveList.SavedSticker -> shownSavedStickers.map { sticker -> sticker.id.toString() }
            ArchiveList.MySticker -> shownMyStickers.map { sticker -> sticker.id }
            ArchiveList.Template -> shownTemplates.map { template -> template.id.toString() }
        }

    val isAllSelected: Boolean
        get() = visibleKeys.isNotEmpty() && selectedKeys.containsAll(elements = visibleKeys)

    private fun <T> List<T>.sortedBySavedTime(
        sortOrder: ArchiveSortOrder,
        savedAtMillis: (T) -> Long,
    ): List<T> =
        when (sortOrder) {
            ArchiveSortOrder.Recent -> sortedByDescending(selector = savedAtMillis)
            // TODO: 복사하거나 사진에 쓴 횟수를 기기에 저장해 많이 쓴 순으로 정렬한다. 횟수가 같으면 최근 순이다.
            //  그전까지는 최근 순으로 보여 준다.
            ArchiveSortOrder.Frequent -> sortedByDescending(selector = savedAtMillis)
            ArchiveSortOrder.Oldest -> sortedBy(selector = savedAtMillis)
        }

    private fun hiddenKeys(list: ArchiveList): Set<String> =
        removedKeys[list].orEmpty() + pendingDeletion?.takeIf { it.list == list }?.keys.orEmpty()
}
