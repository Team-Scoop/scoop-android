package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult
import com.hachiware.scoop.domain.edit.model.EditHistory
import com.hachiware.scoop.domain.sticker.model.Usage
import com.hachiware.scoop.feature.edit.impl.sticker.stickerFilePath
import com.hachiware.scoop.feature.edit.impl.sticker.stickerUrl

internal class EditReducer : Reducer<EditUiState, EditEvent, EditSideEffect> {
    override fun reduce(
        currentState: EditUiState,
        event: EditEvent,
    ): ReducerResult<EditUiState, EditSideEffect> = when (event) {
        is EditEvent.RequestEdit -> ReducerResult(
            newState = currentState,
            sideEffects = listOf(
                EditSideEffect.LoadEdit,
                EditSideEffect.ObserveMyStickers,
                EditSideEffect.LoadPhotoColors(imageUri = currentState.imageUri),
            ),
        )

        is EditEvent.EditLoaded -> ReducerResult(
            newState = currentState.copy(title = event.title),
        )

        is EditEvent.PhotoColorsLoaded -> ReducerResult(
            newState = currentState.copy(
                backgroundGradient = event.colors.gradient,
                photoLuminance = event.colors.luminance,
            ),
        )

        is EditEvent.TitleChanged -> ReducerResult(
            newState = currentState.copy(title = event.title),
        )

        is EditEvent.NextClicked -> ReducerResult(
            newState = currentState.copy(
                mode = EditMode.Sharing,
                selectedStickerId = null,
                isOverflowWarningVisible = false,
                pendingStickerKeys = emptyList(),
            ),
            sideEffects = currentState.cancelRemoteStickers(),
        )

        is EditEvent.StickerToolClicked -> ReducerResult(
            newState = currentState.copy(mode = EditMode.Sticker),
        )

        is EditEvent.TemplateToolClicked -> ReducerResult(
            newState = currentState.copy(mode = EditMode.Template),
        )

        is EditEvent.SavedTemplatesLoaded -> ReducerResult(
            newState = currentState.copy(savedTemplates = event.templates),
        )

        // 앱이 모르는 무드는 보여 줄 탭이 없으므로 버린다.
        is EditEvent.MoodTemplatesLoaded -> ReducerResult(
            newState = currentState.copy(
                moodTemplates = buildMap {
                    event.groups.forEach { group ->
                        group.templateMood?.let { mood -> put(key = mood, value = group.templates) }
                    }
                },
            ),
        )

        is EditEvent.TemplateMoodClicked -> ReducerResult(
            newState = currentState.copy(selectedTemplateMood = event.mood),
        )

        // 받아 오는 중인 템플릿을 다시 눌러도 처음부터 받지 않는다.
        is EditEvent.TemplateClicked ->
            if (currentState.mode != EditMode.Template || currentState.applyingTemplateId == event.templateId) {
                ReducerResult(newState = currentState)
            } else {
                ReducerResult(
                    newState = currentState.copy(applyingTemplateId = event.templateId),
                    sideEffects = listOf(
                        element = EditSideEffect.LoadTemplateStickers(templateId = event.templateId),
                    ),
                )
            }

        is EditEvent.TemplateStickersReady -> if (currentState.applyingTemplateId != event.templateId) {
            ReducerResult(newState = currentState)
        } else {
            ReducerResult(
                newState = currentState.copy(
                    history = currentState.history.commit(
                        next = currentState.history.present.replaceStickers(placements = event.stickers),
                    ),
                    selectedStickerId = null,
                    applyingTemplateId = null,
                ),
                sideEffects = listOf(
                    element = EditSideEffect.RecordTemplateUsage(templateId = event.templateId),
                ),
            )
        }

        is EditEvent.TemplateApplyFailed -> if (currentState.applyingTemplateId != event.templateId) {
            ReducerResult(newState = currentState)
        } else {
            ReducerResult(newState = currentState.copy(applyingTemplateId = null))
        }

        is EditEvent.StickerTabClicked -> ReducerResult(
            newState = currentState.copy(stickerTab = event.tab),
        )

        is EditEvent.MyStickersLoaded -> ReducerResult(
            newState = currentState.copy(myStickers = event.stickers),
        )

        is EditEvent.SavedStickersLoaded -> ReducerResult(
            newState = currentState.copy(savedStickers = event.stickers),
        )

        is EditEvent.CatalogStickersLoaded -> ReducerResult(
            newState = currentState.copy(catalogStickers = event.stickers),
        )

        is EditEvent.StickerAdded -> ReducerResult(
            newState = currentState.withStickerAdded(stickerKey = event.stickerKey),
            sideEffects = currentState.recordStickerUsage(stickerKey = event.stickerKey),
        )

        // 이미지를 받지 못한 스티커가 보이지 않는 채로 놓이지 않도록, 받은 뒤에 놓는다.
        is EditEvent.RemoteStickerClicked -> ReducerResult(
            newState = currentState.copy(
                pendingStickerKeys = currentState.pendingStickerKeys + event.stickerKey,
            ),
            sideEffects = listOf(
                element = EditSideEffect.LoadRemoteSticker(stickerKey = event.stickerKey),
            ),
        )

        is EditEvent.RemoteStickerReady -> if (event.stickerKey !in currentState.pendingStickerKeys) {
            ReducerResult(newState = currentState)
        } else {
            ReducerResult(
                newState = currentState.withStickerAdded(stickerKey = event.stickerKey).copy(
                    pendingStickerKeys = currentState.pendingStickerKeys - event.stickerKey,
                ),
                sideEffects = currentState.recordStickerUsage(stickerKey = event.stickerKey),
            )
        }

        is EditEvent.RemoteStickerFailed -> ReducerResult(
            newState = currentState.copy(
                pendingStickerKeys = currentState.pendingStickerKeys - event.stickerKey,
            ),
        )

        is EditEvent.StickerDuplicateClicked -> {
            val document = currentState.history.present
            if (!document.contains(id = event.id)) {
                ReducerResult(newState = currentState)
            } else {
                ReducerResult(
                    newState = currentState.copy(
                        history = currentState.history.commit(next = document.duplicateSticker(id = event.id)),
                        selectedStickerId = document.nextStickerId,
                    ),
                )
            }
        }

        is EditEvent.StickerGestureStarted -> ReducerResult(
            newState = currentState.copy(selectedStickerId = event.id),
        )

        is EditEvent.StickerTransformCommitted -> {
            val moved = currentState.history.present.updateTransform(
                id = event.id,
                transform = event.transform,
            )
            ReducerResult(
                newState = currentState.copy(
                    // 한 번에 되돌릴 수 있도록 위치와 순서를 함께 커밋한다.
                    history = currentState.history.commit(
                        next = if (event.bringToFront) moved.bringToFront(id = event.id) else moved,
                    ),
                ),
            )
        }

        is EditEvent.PhotoTransformCommitted -> ReducerResult(
            newState = currentState.copy(
                history = currentState.history.commit(
                    next = currentState.history.present.copy(photoTransform = event.transform),
                ),
            ),
        )

        is EditEvent.StickerOverflowed ->
            if (currentState.hasShownOverflowWarning || currentState.mode != EditMode.Editing) {
                ReducerResult(newState = currentState)
            } else {
                ReducerResult(
                    newState = currentState.copy(
                        isOverflowWarningVisible = true,
                        hasShownOverflowWarning = true,
                    ),
                )
            }

        is EditEvent.OverflowWarningDismissed -> ReducerResult(
            newState = currentState.copy(isOverflowWarningVisible = false),
        )

        is EditEvent.StickerDeleted -> ReducerResult(
            newState = currentState.withHistory(
                history = currentState.history.commit(
                    next = currentState.history.present.removeSticker(id = event.id),
                ),
            ),
        )

        is EditEvent.CanvasTapped -> ReducerResult(
            newState = currentState.copy(
                mode = if (currentState.mode.isPanelOpen) EditMode.Editing else currentState.mode,
                selectedStickerId = null,
                applyingTemplateId = null,
            ),
            sideEffects = currentState.cancelTemplateStickers(),
        )

        is EditEvent.UndoClicked -> currentState.navigateHistory(history = currentState.history.undo())

        is EditEvent.RedoClicked -> currentState.navigateHistory(history = currentState.history.redo())

        is EditEvent.BackClicked -> if (currentState.isProcessing) {
            ReducerResult(newState = currentState)
        } else {
            when (currentState.mode) {
                EditMode.Sharing, EditMode.Sticker, EditMode.Template -> ReducerResult(
                    newState = currentState.copy(mode = EditMode.Editing, applyingTemplateId = null),
                    sideEffects = currentState.cancelTemplateStickers(),
                )

                EditMode.Editing -> if (currentState.hasEditHistory) {
                    ReducerResult(newState = currentState.copy(isExitPopupVisible = true))
                } else {
                    ReducerResult(
                        newState = currentState,
                        sideEffects = listOf(element = EditSideEffect.NavigateBack),
                    )
                }
            }
        }

        // 연달아 눌러도 한 번만 저장한다.
        is EditEvent.SaveClicked -> if (currentState.isProcessing || currentState.mode != EditMode.Sharing) {
            ReducerResult(newState = currentState)
        } else {
            ReducerResult(
                newState = currentState.copy(isSaving = true, saveResult = null),
                sideEffects = listOf(
                    element = EditSideEffect.SaveImage(export = currentState.export),
                ),
            )
        }

        is EditEvent.SaveSucceeded -> ReducerResult(
            newState = currentState.copy(
                isSaving = false,
                saveResult = SaveResult.Success(imageUri = event.imageUri),
            ),
        )

        is EditEvent.SaveFailed -> ReducerResult(
            newState = currentState.copy(isSaving = false, saveResult = SaveResult.Failure),
        )

        is EditEvent.SaveResultDismissed -> ReducerResult(
            newState = currentState.copy(saveResult = null),
        )

        // 결과를 닫으므로 연달아 눌러도 한 번만 연다.
        is EditEvent.OpenSavedImageClicked -> when (val result = currentState.saveResult) {
            is SaveResult.Success -> ReducerResult(
                newState = currentState.copy(saveResult = null),
                sideEffects = listOf(element = EditSideEffect.OpenImage(imageUri = result.imageUri)),
            )

            SaveResult.Failure, SaveResult.ShareFailure, null -> ReducerResult(newState = currentState)
        }

        is EditEvent.InstagramShareClicked -> when {
            currentState.isProcessing || currentState.mode != EditMode.Sharing ->
                ReducerResult(newState = currentState)

            !event.isInstagramInstalled -> ReducerResult(
                newState = currentState.copy(isInstagramPopupVisible = true),
            )

            else -> ReducerResult(
                newState = currentState.copy(isSharing = true, saveResult = null),
                sideEffects = listOf(
                    element = EditSideEffect.CreateStoryImage(export = currentState.export),
                ),
            )
        }

        is EditEvent.ShareImageReady -> ReducerResult(
            newState = currentState.copy(isSharing = false),
            sideEffects = listOf(element = EditSideEffect.OpenInstagramStory(imageUri = event.imageUri)),
        )

        is EditEvent.ShareSheetClicked -> if (currentState.isProcessing || currentState.mode != EditMode.Sharing) {
            ReducerResult(newState = currentState)
        } else {
            ReducerResult(
                newState = currentState.copy(isSharing = true, saveResult = null),
                sideEffects = listOf(
                    element = EditSideEffect.CreateShareSheetImage(export = currentState.export),
                ),
            )
        }

        is EditEvent.ShareSheetImageReady -> ReducerResult(
            newState = currentState.copy(isSharing = false),
            sideEffects = listOf(element = EditSideEffect.OpenShareSheet(imageUri = event.imageUri)),
        )

        is EditEvent.ShareFailed -> ReducerResult(
            newState = currentState.copy(isSharing = false, saveResult = SaveResult.ShareFailure),
        )

        is EditEvent.InstagramPopupDismissed -> ReducerResult(
            newState = currentState.copy(isInstagramPopupVisible = false),
        )

        // 팝업을 닫으므로 연달아 눌러도 한 번만 이동한다.
        is EditEvent.PlayStoreClicked -> if (currentState.isInstagramPopupVisible) {
            ReducerResult(
                newState = currentState.copy(isInstagramPopupVisible = false),
                sideEffects = listOf(element = EditSideEffect.OpenPlayStore),
            )
        } else {
            ReducerResult(newState = currentState)
        }

        is EditEvent.ExitPopupDismissed -> ReducerResult(
            newState = currentState.copy(isExitPopupVisible = false),
        )

        // 나가기를 연달아 눌러도 화면은 한 번만 벗어난다.
        is EditEvent.ExitConfirmed -> if (currentState.isExitPopupVisible) {
            ReducerResult(
                newState = currentState.copy(isExitPopupVisible = false),
                sideEffects = listOf(element = EditSideEffect.NavigateBack),
            )
        } else {
            ReducerResult(newState = currentState)
        }
    }

    private fun EditUiState.withStickerAdded(stickerKey: String): EditUiState {
        val document = history.present
        return copy(
            history = history.commit(next = document.addSticker(stickerKey = stickerKey)),
            selectedStickerId = document.nextStickerId,
        )
    }

    /** 패널에 보여 준 목록에서 스티커 ID를 찾는다. ID를 모르면 세지 않는다. */
    private fun EditUiState.recordStickerUsage(stickerKey: String): List<EditSideEffect> {
        val url = stickerUrl(stickerKey = stickerKey)
        val path = stickerFilePath(stickerKey = stickerKey)
        val usage = when {
            url != null -> catalogStickerId(url = url)
                ?.let { stickerId -> Usage.CatalogSticker(stickerId = stickerId) }

            path != null -> myStickers.firstOrNull { sticker -> sticker.imagePath == path }
                ?.let { sticker -> Usage.MySticker(stickerId = sticker.id) }

            else -> null
        } ?: return emptyList()
        return listOf(element = EditSideEffect.RecordStickerUsage(usage = usage))
    }

    private fun EditUiState.catalogStickerId(url: String): Long? =
        savedStickers.firstOrNull { sticker -> sticker.imageUrl == url }?.id
            ?: catalogStickers.firstOrNull { sticker -> sticker.stickerUrl == url }?.id

    /** 늦게 도착한 템플릿이나 스티커가 다시 실행할 기록을 지우지 않도록 받는 중인 것을 취소한다. */
    private fun EditUiState.navigateHistory(
        history: EditHistory,
    ): ReducerResult<EditUiState, EditSideEffect> = ReducerResult(
        newState = withHistory(history = history).copy(
            applyingTemplateId = null,
            pendingStickerKeys = emptyList(),
        ),
        sideEffects = cancelTemplateStickers() + cancelRemoteStickers(),
    )

    private fun EditUiState.cancelTemplateStickers(): List<EditSideEffect> =
        if (applyingTemplateId == null) emptyList() else listOf(element = EditSideEffect.CancelTemplateStickers)

    private fun EditUiState.cancelRemoteStickers(): List<EditSideEffect> =
        if (pendingStickerKeys.isEmpty()) emptyList() else listOf(element = EditSideEffect.CancelRemoteStickers)

    private fun EditUiState.withHistory(history: EditHistory): EditUiState = copy(
        history = history,
        selectedStickerId = selectedStickerId?.takeIf { id -> history.present.contains(id = id) },
        isOverflowWarningVisible = false,
    )
}
