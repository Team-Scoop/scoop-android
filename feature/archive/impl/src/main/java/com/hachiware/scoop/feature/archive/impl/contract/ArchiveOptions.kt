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

/** 보관함에 놓이는 목록. 목록끼리 항목의 키가 겹칠 수 있어 삭제한 항목은 목록별로 구분한다. */
internal enum class ArchiveList { SavedSticker, MySticker, Template }

/** 아직 실행 취소할 수 있는 삭제. */
internal data class ArchiveDeletion(
    val id: Int,
    val list: ArchiveList,
    val keys: Set<String>,
)

/** 스티커와 템플릿 목록의 정렬 기준. */
internal enum class ArchiveSortOrder(val label: String) {
    Recent(label = "최근 보관한 순"),
    Frequent(label = "자주 쓴 순"),
    Oldest(label = "오래된 순"),
}
