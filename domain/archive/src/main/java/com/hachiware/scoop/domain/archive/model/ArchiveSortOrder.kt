package com.hachiware.scoop.domain.archive.model

import com.hachiware.scoop.data.archive.model.ArchiveSortOrdersModel

/**
 * 보관함 목록의 정렬 기준.
 *
 * @property storedValue 기기에 저장하는 값. 바꾸면 이미 저장한 기준을 잃는다.
 */
enum class ArchiveSortOrder(internal val storedValue: String) {
    Recent(storedValue = "recent"),
    Frequent(storedValue = "frequent"),
    Oldest(storedValue = "oldest"),
}

/** 탭별로 기억하는 정렬 기준. */
data class ArchiveSortOrders(
    val sticker: ArchiveSortOrder,
    val template: ArchiveSortOrder,
)

internal fun ArchiveSortOrdersModel.toArchiveSortOrders(): ArchiveSortOrders = ArchiveSortOrders(
    sticker = sticker.toArchiveSortOrder(),
    template = template.toArchiveSortOrder(),
)

/** 고른 적이 없거나 알 수 없는 값이면 최근 순이다. */
private fun String?.toArchiveSortOrder(): ArchiveSortOrder =
    ArchiveSortOrder.entries.firstOrNull { sortOrder -> sortOrder.storedValue == this }
        ?: ArchiveSortOrder.Recent
