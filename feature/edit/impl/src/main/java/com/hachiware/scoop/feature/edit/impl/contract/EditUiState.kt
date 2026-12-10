package com.hachiware.scoop.feature.edit.impl.contract

internal enum class EditMode {
    Editing,
    Sharing,
    Sticker,
}

/** 스티커 단계의 분류 탭이다. 선언 순서대로 표시한다. */
internal enum class StickerCategory(val label: String) {
    Minimal(label = "미니멀"),
    Trend(label = "트렌드"),
    Travel(label = "여행"),
    Mood(label = "감성"),
    Humor(label = "유머"),
}

/** 편집 화면에 표시할 상태. */
internal data class EditUiState(
    val imageUri: String = "",
    val title: String = "",
    val mode: EditMode = EditMode.Editing,
    val stickerCategory: StickerCategory = StickerCategory.Minimal,
)
