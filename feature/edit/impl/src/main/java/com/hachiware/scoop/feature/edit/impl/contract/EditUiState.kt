package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.edit.model.EditHistory
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.domain.sticker.model.MySticker
import com.hachiware.scoop.feature.edit.impl.export.PhotoGradient

internal enum class EditMode {
    Editing,
    Sharing,
    Sticker,
}

internal enum class StickerCategory(val label: String) {
    MyStickers(label = "내 스티커"),
    YearEnd(label = "연말"),
    Travel(label = "여행"),
    Animal(label = "동물"),
    Humor(label = "유머"),
    Pixel(label = "픽셀"),
    Minimal(label = "미니멀"),
    Kitsch(label = "키치"),
}

/** 공유는 인스타그램이 열리는 것으로 성공을 알 수 있어 실패만 있다. */
internal sealed interface SaveResult {
    data class Success(val imageUri: String) : SaveResult

    data object Failure : SaveResult

    data object ShareFailure : SaveResult
}

internal data class EditUiState(
    val imageUri: String = "",
    val title: String = "",
    val backgroundGradient: PhotoGradient? = null,
    val mode: EditMode = EditMode.Editing,
    val stickerCategory: StickerCategory = StickerCategory.YearEnd,
    /** 사용자가 저장한 스티커. 최근 것이 앞에 온다. */
    val myStickers: List<MySticker> = emptyList(),
    val history: EditHistory = EditHistory(),
    val selectedStickerId: Long? = null,
    val isExitPopupVisible: Boolean = false,
    val isSaving: Boolean = false,
    val saveResult: SaveResult? = null,
    val isSharing: Boolean = false,
    val isInstagramPopupVisible: Boolean = false,
) {
    val stickers: List<PlacedSticker> get() = history.present.stickers

    val isProcessing: Boolean get() = isSaving || isSharing

    val hasEditHistory: Boolean get() = history.canUndo || history.canRedo
}
