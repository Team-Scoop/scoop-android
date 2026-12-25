package com.hachiware.scoop.data.archive.model

/** 탭별로 저장한 정렬 기준. 고른 적이 없는 탭은 `null`이다. */
data class ArchiveSortOrdersModel(
    val sticker: String?,
    val template: String?,
)
