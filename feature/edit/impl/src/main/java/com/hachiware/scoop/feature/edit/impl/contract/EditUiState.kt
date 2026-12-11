package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.edit.model.EditHistory
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.feature.edit.impl.export.PhotoGradient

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

/** 토스트로 알려줄 저장·공유의 결과다. 공유는 인스타그램이 열리는 것으로 성공을 알 수 있어 실패만 있다. */
internal sealed interface SaveResult {
    /** @property imageUri 저장한 이미지의 `content://` URI 문자열. */
    data class Success(val imageUri: String) : SaveResult

    data object Failure : SaveResult

    data object ShareFailure : SaveResult
}

/**
 * 편집 화면에 표시할 상태.
 *
 * @property backgroundGradient 사진 뒤에 깔 배경색. 아직 뽑지 못했으면 null.
 * @property history 편집 문서와 실행 취소·다시 실행 기록.
 * @property selectedStickerId 선택 핸들을 보여줄 스티커. 없으면 null.
 * @property isExitPopupVisible 편집 중단 팝업을 띄울지 여부.
 * @property isSaving 사진을 저장하는 중인지 여부.
 * @property isSharing 공유할 이미지를 만드는 중인지 여부.
 * @property saveResult 알려줄 저장·공유 결과. 없으면 null.
 * @property isInstagramPopupVisible 인스타그램 미설치 팝업을 띄울지 여부.
 */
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

    /** 저장이나 공유를 처리하는 중에는 편집으로 돌아가거나 다시 저장·공유할 수 없다. */
    val isProcessing: Boolean get() = isSaving || isSharing

    /** 실행 취소나 다시 실행할 기록이 남아 있으면 화면을 벗어나기 전에 확인한다. */
    val hasEditHistory: Boolean get() = history.canUndo || history.canRedo
}
