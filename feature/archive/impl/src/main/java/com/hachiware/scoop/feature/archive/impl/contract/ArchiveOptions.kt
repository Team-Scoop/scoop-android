package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.domain.archive.model.ArchiveSortOrder
import com.hachiware.scoop.domain.sticker.model.Usage
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerItem

/** 보관함 상단에서 고르는 탭. */
internal enum class ArchiveTab(val label: String) {
    Sticker(label = "스티커"),
    Template(label = "템플릿"),
}

/** 스티커 탭의 필터. 고른 필터가 화면의 맨 앞에 놓인다. */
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

/** '내 사진으로 꾸미기'나 '나만의 스티커 만들기'를 누른 뒤의 진행 상태. */
internal sealed interface ArchiveStickerUse {
    data object Idle : ArchiveStickerUse

    /** 편집기에 넘길 [stickers]의 이미지 파일을 준비하고 있다. 꾸밀 사진까지 고르면 [usage]를 센다. */
    data class Preparing(
        val stickers: List<ArchiveStickerItem>,
        val usage: Usage,
    ) : ArchiveStickerUse

    data object PickingPhoto : ArchiveStickerUse

    /** 준비하지 못한 스티커가 있어 안내를 띄웠다. 다시 누를 수 있다. */
    data object Failed : ArchiveStickerUse
}

internal val ArchiveSortOrder.label: String
    get() = when (this) {
        ArchiveSortOrder.Recent -> "최근 보관한 순"
        ArchiveSortOrder.Frequent -> "자주 쓴 순"
        ArchiveSortOrder.Oldest -> "오래된 순"
    }

/** 서버에 오래된 순으로 요청하는 기준인지 여부. 나머지 기준은 최근 순으로 받는다. */
internal val ArchiveSortOrder.isOldestFirst: Boolean
    get() = this == ArchiveSortOrder.Oldest

/** 정렬 버튼을 누를 때마다 순환하는 다음 기준. */
internal fun ArchiveSortOrder.next(): ArchiveSortOrder =
    ArchiveSortOrder.entries[(ordinal + 1) % ArchiveSortOrder.entries.size]
