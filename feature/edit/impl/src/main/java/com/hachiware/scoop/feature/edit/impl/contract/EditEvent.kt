package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.edit.model.StickerPlacement
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.domain.sticker.model.MySticker
import com.hachiware.scoop.domain.sticker.model.SavedSticker
import com.hachiware.scoop.domain.sticker.model.StickerItem
import com.hachiware.scoop.domain.template.model.ArchivedTemplate
import com.hachiware.scoop.domain.template.model.MoodTemplatesGroup
import com.hachiware.scoop.domain.template.model.TemplateMood
import com.hachiware.scoop.feature.edit.impl.export.PhotoColors

internal data class RemoteStickerRequest(val stickerKey: String, val stickerId: Long)

internal sealed interface EditEvent {
    data object RequestEdit : EditEvent
    data class EditLoaded(val title: String) : EditEvent
    data class PhotoColorsLoaded(val colors: PhotoColors) : EditEvent
    data class TitleChanged(val title: String) : EditEvent
    data object NextClicked : EditEvent
    data object BackClicked : EditEvent
    data object ExitPopupDismissed : EditEvent
    data object ExitConfirmed : EditEvent
    data object StickerToolClicked : EditEvent
    data object TemplateToolClicked : EditEvent
    data class SavedTemplatesLoaded(val templates: List<ArchivedTemplate>) : EditEvent
    data class MoodTemplatesLoaded(val groups: List<MoodTemplatesGroup>) : EditEvent

    /** [mood]가 `null`이면 보관한 템플릿 탭이다. */
    data class TemplateMoodClicked(val mood: TemplateMood?) : EditEvent
    data class TemplateClicked(val templateId: Long) : EditEvent
    data class TemplateStickersReady(
        val templateId: Long,
        val stickers: List<StickerPlacement>,
    ) : EditEvent

    data class TemplateApplyFailed(val templateId: Long) : EditEvent
    data class StickerTabClicked(val tab: StickerTab) : EditEvent
    data class StickerAdded(val stickerKey: String) : EditEvent
    data class RemoteStickerClicked(val request: RemoteStickerRequest) : EditEvent
    data class RemoteStickerReady(val request: RemoteStickerRequest) : EditEvent
    data class RemoteStickerFailed(val request: RemoteStickerRequest) : EditEvent
    data class MyStickersLoaded(val stickers: List<MySticker>) : EditEvent
    data class SavedStickersLoaded(val stickers: List<SavedSticker>) : EditEvent
    data class CatalogStickersLoaded(val stickers: List<StickerItem>) : EditEvent
    data class StickerGestureStarted(val id: Long) : EditEvent
    data class StickerTransformCommitted(
        val id: Long,
        val transform: StickerTransform,
        val bringToFront: Boolean,
    ) : EditEvent

    data class PhotoTransformCommitted(val transform: StickerTransform) : EditEvent
    data object StickerOverflowed : EditEvent
    data object OverflowWarningDismissed : EditEvent
    data class StickerDuplicateClicked(val id: Long) : EditEvent
    data class StickerDeleted(val id: Long) : EditEvent
    data object CanvasTapped : EditEvent
    data object UndoClicked : EditEvent
    data object RedoClicked : EditEvent
    data object SaveClicked : EditEvent
    data class SaveSucceeded(val imageUri: String) : EditEvent
    data object SaveFailed : EditEvent
    data object SaveResultDismissed : EditEvent
    data object OpenSavedImageClicked : EditEvent
    data class InstagramShareClicked(val isInstagramInstalled: Boolean) : EditEvent
    data class ShareImageReady(val imageUri: String) : EditEvent
    data object ShareFailed : EditEvent
    data object ShareSheetClicked : EditEvent
    data class ShareSheetImageReady(val imageUri: String) : EditEvent
    data object InstagramPopupDismissed : EditEvent
    data object PlayStoreClicked : EditEvent
}
