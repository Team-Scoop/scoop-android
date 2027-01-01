package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.edit.model.EditHistory
import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.domain.sticker.model.MySticker
import com.hachiware.scoop.domain.sticker.model.SavedSticker
import com.hachiware.scoop.domain.sticker.model.StickerCategory
import com.hachiware.scoop.domain.sticker.model.StickerItem
import com.hachiware.scoop.domain.template.model.ArchivedTemplate
import com.hachiware.scoop.domain.template.model.HomeTemplate
import com.hachiware.scoop.domain.template.model.TemplateMood
import com.hachiware.scoop.feature.edit.impl.export.EditExport
import com.hachiware.scoop.feature.edit.impl.export.ImageLuminance
import com.hachiware.scoop.feature.edit.impl.export.PhotoGradient

internal enum class EditMode {
    Editing,
    Sharing,
    Sticker,
    Template,
    ;

    val isPanelOpen: Boolean get() = this == Sticker || this == Template
}

/** 스티커 패널의 탭. */
internal sealed interface StickerTab {
    data object Saved : StickerTab

    data object MyStickers : StickerTab

    /** 서버가 첫 번째 무드로 나눈 스티커. */
    data class Catalog(val category: StickerCategory) : StickerTab

    companion object {
        /** 서버는 사용자가 만든 스티커([StickerCategory.ME])를 주지 않으므로, 기기에 저장한 [MyStickers]로 대신한다. */
        val entries: List<StickerTab> = listOf(Saved, MyStickers) +
            (StickerCategory.entries - StickerCategory.ME).map { category -> Catalog(category = category) }
    }
}

/** 공유는 대상 화면이 열리는 것으로 성공을 알 수 있어 실패만 있다. */
internal sealed interface SaveResult {
    data class Success(val imageUri: String) : SaveResult

    data object Failure : SaveResult

    data object ShareFailure : SaveResult
}

internal data class EditUiState(
    val imageUri: String = "",
    val title: String = "",
    val backgroundGradient: PhotoGradient? = null,
    /** 상태 바와 뒤로 가기 버튼의 색을 정할 때 쓴다. */
    val photoLuminance: ImageLuminance? = null,
    val mode: EditMode = EditMode.Editing,
    val stickerTab: StickerTab = StickerTab.Catalog(category = StickerCategory.YEAR_END),
    /** 사용자가 저장한 스티커. 최근 것이 앞에 온다. */
    val myStickers: List<MySticker> = emptyList(),
    /** 보관함에 담은 서버 스티커. 최근에 보관한 것이 앞에 온다. */
    val savedStickers: List<SavedSticker> = emptyList(),
    /** 서버가 제공하는 모든 카테고리의 스티커. */
    val catalogStickers: List<StickerItem> = emptyList(),
    /** 보관함에 담은 템플릿. 최근에 보관한 것이 앞에 온다. */
    val savedTemplates: List<ArchivedTemplate> = emptyList(),
    /** 템플릿 패널에서 고른 무드. `null`이면 보관한 템플릿을 보여 준다. */
    val selectedTemplateMood: TemplateMood? = null,
    val moodTemplates: Map<TemplateMood, List<HomeTemplate>> = emptyMap(),
    /** 스티커를 받아 오는 중인 템플릿. 패널을 닫거나 실행 취소·다시 실행을 하면 비워서 늦게 도착한 결과를 버린다. */
    val applyingTemplateId: Long? = null,
    /** 이미지를 받은 뒤 놓을 스티커. 같은 스티커를 여러 번 누르면 누른 만큼 담는다. */
    val pendingStickers: List<RemoteStickerRequest> = emptyList(),
    val history: EditHistory = EditHistory(),
    val selectedStickerId: Long? = null,
    /** 끌기 등을 마친 스티커가 캔버스 밖으로 나가 있음을 알리는 중이다. */
    val isOverflowWarningVisible: Boolean = false,
    /** 위 경고는 편집 화면에 진입한 뒤 한 번만 띄운다. */
    val hasShownOverflowWarning: Boolean = false,
    val isExitPopupVisible: Boolean = false,
    val isSaving: Boolean = false,
    val saveResult: SaveResult? = null,
    val isSharing: Boolean = false,
    val isInstagramPopupVisible: Boolean = false,
) {
    val stickers: List<PlacedSticker> get() = history.present.stickers

    val photoTransform: StickerTransform get() = history.present.photoTransform

    val export: EditExport
        get() = EditExport(
            imageUri = imageUri,
            photoTransform = photoTransform,
            stickers = stickers,
            background = backgroundGradient,
        )

    /** 이 값이 `true`인 동안에만 보관한 스티커를 조회하고 재시도한다. */
    val isSavedStickersVisible: Boolean
        get() = mode == EditMode.Sticker && stickerTab == StickerTab.Saved

    /** 이 값이 `true`인 동안에만 카탈로그 스티커를 조회하고 재시도한다. */
    val isCatalogStickersVisible: Boolean
        get() = mode == EditMode.Sticker && stickerTab is StickerTab.Catalog

    /** 이 값이 `true`인 동안에만 보관한 템플릿을 조회하고 재시도한다. */
    val isSavedTemplatesVisible: Boolean
        get() = mode == EditMode.Template && selectedTemplateMood == null

    /** 이 값이 `true`인 동안에만 무드별 템플릿을 조회하고 재시도한다. */
    val isMoodTemplatesVisible: Boolean
        get() = mode == EditMode.Template && selectedTemplateMood != null

    val isProcessing: Boolean get() = isSaving || isSharing

    val hasEditHistory: Boolean get() = history.canUndo || history.canRedo
}
