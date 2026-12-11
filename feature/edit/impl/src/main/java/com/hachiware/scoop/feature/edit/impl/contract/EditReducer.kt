package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult
import com.hachiware.scoop.domain.edit.model.EditHistory

/**
 * 조회 요청과 화면 이탈은 효과로 전달하고, 조회 결과와 입력은 화면 상태에 반영한다.
 * 뒤로 가기는 저장·공유와 스티커 단계에서는 편집 단계로 돌아가고, 편집 단계에서는 화면을 벗어난다.
 * 편집 기록이 있으면 바로 벗어나지 않고 편집 중단 팝업으로 확인한다.
 *
 * 스티커 추가·복제·삭제와 제스처 하나의 최종 결과를 각각 한 건으로 기록한다. 제스처 도중의 변화는 화면이 직접 그리므로
 * 상태에 반영하지 않는다. 스티커를 추가해도 단계는 바뀌지 않아 스티커 영역이 유지된다.
 * 캔버스의 빈 곳을 탭하면 선택을 해제하며, 스티커 단계에서는 편집 단계로도 돌아간다.
 *
 * 저장과 인스타그램 공유는 저장·공유 단계에서만 시작하고, 시작 시점의 사진과 스티커를 효과에 담아 고정한다. 처리 중에는
 * 다시 저장·공유하거나 뒤로 갈 수 없다. 실패해도 편집 문서는 그대로여서 다시 시도할 수 있다.
 * 인스타그램이 설치되어 있지 않으면 이미지를 만들지 않고 미설치 팝업을 띄운다.
 */
internal class EditReducer : Reducer<EditUiState, EditEvent, EditSideEffect> {
    override fun reduce(
        currentState: EditUiState,
        event: EditEvent,
    ): ReducerResult<EditUiState, EditSideEffect> = when (event) {
        is EditEvent.RequestEdit -> ReducerResult(
            newState = currentState,
            sideEffects = listOf(
                EditSideEffect.LoadEdit,
                EditSideEffect.LoadBackgroundGradient(imageUri = currentState.imageUri),
            ),
        )

        is EditEvent.EditLoaded -> ReducerResult(
            newState = currentState.copy(title = event.title),
        )

        is EditEvent.BackgroundGradientLoaded -> ReducerResult(
            newState = currentState.copy(backgroundGradient = event.gradient),
        )

        is EditEvent.TitleChanged -> ReducerResult(
            newState = currentState.copy(title = event.title),
        )

        is EditEvent.NextClicked -> ReducerResult(
            newState = currentState.copy(mode = EditMode.Sharing, selectedStickerId = null),
        )

        is EditEvent.StickerToolClicked -> ReducerResult(
            newState = currentState.copy(mode = EditMode.Sticker),
        )

        is EditEvent.StickerCategoryClicked -> ReducerResult(
            newState = currentState.copy(stickerCategory = event.category),
        )

        is EditEvent.StickerAdded -> {
            val document = currentState.history.present
            ReducerResult(
                newState = currentState.copy(
                    history = currentState.history.commit(next = document.addSticker(stickerKey = event.stickerKey)),
                    selectedStickerId = document.nextStickerId,
                ),
            )
        }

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

        is EditEvent.StickerTransformCommitted -> ReducerResult(
            newState = currentState.copy(
                history = currentState.history.commit(
                    next = currentState.history.present.updateTransform(
                        id = event.id,
                        transform = event.transform
                    ),
                ),
            ),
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
                mode = if (currentState.mode == EditMode.Sticker) EditMode.Editing else currentState.mode,
                selectedStickerId = null,
            ),
        )

        is EditEvent.UndoClicked -> ReducerResult(
            newState = currentState.withHistory(history = currentState.history.undo()),
        )

        is EditEvent.RedoClicked -> ReducerResult(
            newState = currentState.withHistory(history = currentState.history.redo()),
        )

        is EditEvent.BackClicked -> if (currentState.isProcessing) {
            ReducerResult(newState = currentState)
        } else {
            when (currentState.mode) {
                EditMode.Sharing, EditMode.Sticker -> ReducerResult(
                    newState = currentState.copy(mode = EditMode.Editing),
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
                    element = EditSideEffect.SaveImage(
                        imageUri = currentState.imageUri,
                        stickers = currentState.stickers,
                    ),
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
                    element = EditSideEffect.CreateStoryImage(
                        imageUri = currentState.imageUri,
                        stickers = currentState.stickers,
                    ),
                ),
            )
        }

        is EditEvent.ShareImageReady -> ReducerResult(
            newState = currentState.copy(isSharing = false),
            sideEffects = listOf(element = EditSideEffect.OpenInstagramStory(imageUri = event.imageUri)),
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

    /** 기록이 바뀐 뒤 사라진 스티커의 선택을 해제한다. */
    private fun EditUiState.withHistory(history: EditHistory): EditUiState = copy(
        history = history,
        selectedStickerId = selectedStickerId?.takeIf { id -> history.present.contains(id = id) },
    )
}
