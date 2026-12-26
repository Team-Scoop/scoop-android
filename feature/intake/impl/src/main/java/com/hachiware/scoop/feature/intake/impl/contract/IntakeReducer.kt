package com.hachiware.scoop.feature.intake.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

internal class IntakeReducer : Reducer<IntakeUiState, IntakeEvent, IntakeSideEffect> {
    override fun reduce(
        currentState: IntakeUiState,
        event: IntakeEvent,
    ): ReducerResult<IntakeUiState, IntakeSideEffect> {
        if (currentState.isLeaving || (currentState.isSaving && event == IntakeEvent.BackClicked)) {
            return reducerResult(newState = currentState)
        }
        return reduceActive(currentState = currentState, event = event)
    }

    private fun reduceActive(
        currentState: IntakeUiState,
        event: IntakeEvent,
    ): ReducerResult<IntakeUiState, IntakeSideEffect> = when (event) {
        IntakeEvent.BackClicked -> reducerResult(
            newState = currentState.copy(isLeaving = true),
            sideEffect = IntakeSideEffect.NavigateToBack,
        )

        is IntakeEvent.ImagePicked -> if (currentState.isBusy) {
            reducerResult(newState = currentState)
        } else {
            reducerResult(
                newState = currentState.copy(isLoadingImage = true, error = null),
                sideEffect = IntakeSideEffect.LoadImage(imageUri = event.imageUri),
            )
        }

        // 새 사진을 열면 이전 사진의 선택은 비운다.
        is IntakeEvent.ImageLoaded -> reducerResult(
            newState = IntakeUiState(image = event.image, isGuideVisible = true),
        )

        IntakeEvent.GuideFinished -> reducerResult(
            newState = currentState.copy(isGuideVisible = false),
        )

        // 추출 중에 초기화하면 늦게 온 결과가 다시 선택되므로 무시한다.
        IntakeEvent.ResetClicked -> reducerResult(
            newState = if (currentState.isBusy) {
                currentState
            } else {
                currentState.copy(selection = null, error = null)
            },
        )

        IntakeEvent.SaveClicked -> {
            val cutout = currentState.selection?.cutout
            if (cutout == null || currentState.isBusy) {
                reducerResult(newState = currentState)
            } else {
                reducerResult(
                    newState = currentState.copy(isSaving = true, error = null),
                    sideEffect = IntakeSideEffect.SaveSticker(cutout = cutout),
                )
            }
        }

        IntakeEvent.StickerSaved -> if (currentState.isSaving) {
            reducerResult(
                newState = currentState.copy(isSaving = false, isLeaving = true),
                sideEffect = IntakeSideEffect.FinishWithSavedSticker,
            )
        } else {
            reducerResult(newState = currentState)
        }

        IntakeEvent.SaveFailed -> reducerResult(
            newState = currentState.copy(isSaving = false, error = IntakeError.SaveFailed),
        )

        IntakeEvent.ImageLoadFailed -> reducerResult(
            newState = currentState.copy(
                isLoadingImage = false,
                error = IntakeError.ImageLoadFailed,
            ),
        )

        is IntakeEvent.PromptGiven -> {
            val image = currentState.image
            if (image == null || currentState.isBusy) {
                reducerResult(newState = currentState)
            } else {
                reducerResult(
                    newState = currentState.copy(
                        extractingPrompt = event.prompt,
                        selection = null,
                        error = null,
                    ),
                    sideEffect = IntakeSideEffect.ExtractObject(
                        image = image,
                        prompt = event.prompt
                    ),
                )
            }
        }

        is IntakeEvent.ObjectExtracted -> reducerResult(
            newState = currentState.copy(
                extractingPrompt = null,
                selection = currentState.extractingPrompt?.let {
                    ObjectSelection(
                        prompt = event.prompt,
                        contours = event.contours,
                        cutout = event.cutout,
                    )
                },
            ),
        )

        IntakeEvent.ObjectNotFound -> reducerResult(
            newState = currentState.copy(
                extractingPrompt = null,
                error = IntakeError.ObjectNotFound,
            ),
        )

        IntakeEvent.ExtractionFailed -> reducerResult(
            newState = currentState.copy(
                extractingPrompt = null,
                error = IntakeError.ExtractionFailed,
            ),
        )
    }
}
