package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.edit.model.EditHistory
import com.hachiware.scoop.domain.edit.model.PlacedSticker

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

/**
 * 편집 화면에 표시할 상태.
 *
 * @property history 편집 문서와 실행 취소·다시 실행 기록.
 * @property selectedStickerId 선택 핸들을 보여줄 스티커. 없으면 null.
 */
internal data class EditUiState(
    val imageUri: String = "",
    val title: String = "",
    val mode: EditMode = EditMode.Editing,
    val stickerCategory: StickerCategory = StickerCategory.Minimal,
    val history: EditHistory = EditHistory(),
    val selectedStickerId: Long? = null,
) {
    val stickers: List<PlacedSticker> get() = history.present.stickers
}
