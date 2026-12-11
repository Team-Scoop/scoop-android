package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.edit.model.EditHistory
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.feature.edit.impl.export.PhotoGradient

internal enum class EditMode {
    Editing,
    Sharing,
    Sticker,
}

internal enum class StickerCategory(val label: String) {
    Minimal(label = "미니멀"),
    Trend(label = "트렌드"),
    Travel(label = "여행"),
    Mood(label = "감성"),
    Humor(label = "유머"),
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
    val stickerCategory: StickerCategory = StickerCategory.Minimal,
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
