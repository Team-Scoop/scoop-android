package com.hachiware.scoop.feature.archive.impl.contract

/** 보관함 상단에서 고르는 탭. */
internal enum class ArchiveTab(val label: String) {
    Sticker(label = "스티커"),
    Template(label = "템플릿"),
}

/** 스티커 탭의 필터. 선언 순서가 화면에 놓이는 순서다. */
internal enum class ArchiveStickerFilter(val label: String) {
    Saved(label = "저장한 스티커"),
    Mine(label = "나만의 스티커"),
}

/** 스티커와 템플릿 목록의 정렬 기준. */
internal enum class ArchiveSortOrder(val label: String) {
    Recent(label = "최근 보관한 순"),
    Frequent(label = "자주 쓴 순"),
    Oldest(label = "오래된 순"),
}
