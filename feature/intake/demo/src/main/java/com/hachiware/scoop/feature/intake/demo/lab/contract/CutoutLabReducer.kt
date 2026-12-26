package com.hachiware.scoop.feature.intake.demo.lab.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult
import com.hachiware.scoop.feature.intake.demo.lab.DragJudgement
import com.hachiware.scoop.feature.intake.demo.lab.DragShape
import com.hachiware.scoop.feature.intake.demo.lab.Prompt

internal class CutoutLabReducer : Reducer<CutoutLabUiState, CutoutLabEvent, CutoutLabSideEffect> {
    override fun reduce(
        currentState: CutoutLabUiState,
        event: CutoutLabEvent,
    ): ReducerResult<CutoutLabUiState, CutoutLabSideEffect> = when (event) {
        is CutoutLabEvent.ImagesPicked -> showImage(
            currentState = currentState,
            imageUris = event.imageUris,
            index = 0,
        )

        is CutoutLabEvent.IndexChanged -> showImage(
            currentState = currentState,
            imageUris = currentState.imageUris,
            index = event.index,
        )

        is CutoutLabEvent.Tapped -> select(
            currentState = currentState,
            prompt = Prompt.Tap(point = event.point),
            dragJudgement = null,
        )

        is CutoutLabEvent.Dragged -> select(
            currentState = currentState,
            prompt = when (event.path.judgement.shape) {
                DragShape.Lasso -> Prompt.Lasso(points = event.path.points)
                DragShape.Paint -> Prompt.Paint(points = event.path.points)
            },
            dragJudgement = event.path.judgement,
        )

        // 같은 입력으로 다시 찾아 옵션에 따른 차이를 견준다.
        is CutoutLabEvent.OptionsChanged -> if (currentState.isBusy) {
            reducerResult(newState = currentState)
        } else {
            extract(
                currentState = currentState.copy(options = event.options),
                prompt = currentState.prompt,
            )
        }

        is CutoutLabEvent.ViewChanged -> reducerResult(
            newState = currentState.copy(view = event.view),
        )

        is CutoutLabEvent.WorkEvent -> reducerResult(
            newState = if (event.photoId == currentState.photoId) {
                applyWork(currentState = currentState, event = event)
            } else {
                currentState
            },
        )
    }

    /** 고른 옵션과 보기는 사진을 바꿔도 유지한다. */
    private fun showImage(
        currentState: CutoutLabUiState,
        imageUris: List<String>,
        index: Int,
    ): ReducerResult<CutoutLabUiState, CutoutLabSideEffect> {
        val imageUri = imageUris.getOrNull(index = index)
            ?: return reducerResult(newState = currentState)
        val newState = CutoutLabUiState(
            imageUris = imageUris,
            index = index,
            photoId = currentState.photoId + 1,
            isPreparing = true,
            options = currentState.options,
            view = currentState.view,
        )
        return reducerResult(
            newState = newState,
            sideEffect = CutoutLabSideEffect.PrepareImage(
                photoId = newState.photoId,
                imageUri = imageUri,
                method = newState.options.method,
            ),
        )
    }

    private fun select(
        currentState: CutoutLabUiState,
        prompt: Prompt,
        dragJudgement: DragJudgement?,
    ): ReducerResult<CutoutLabUiState, CutoutLabSideEffect> {
        if (currentState.image == null || currentState.isBusy) {
            return reducerResult(newState = currentState)
        }
        val extraction = extract(
            currentState = currentState.copy(dragJudgement = dragJudgement),
            prompt = prompt,
        )
        val log = dragJudgement?.let { CutoutLabSideEffect.LogDragJudgement(judgement = it) }
        return reducerResult(
            newState = extraction.newState,
            sideEffects = listOfNotNull(element = log) + extraction.sideEffects,
        )
    }

    private fun extract(
        currentState: CutoutLabUiState,
        prompt: Prompt?,
    ): ReducerResult<CutoutLabUiState, CutoutLabSideEffect> {
        val image = currentState.image
        if (image == null || prompt == null) return reducerResult(newState = currentState)
        return reducerResult(
            newState = currentState.copy(
                isExtracting = true,
                prompt = prompt,
                foundPrompt = null,
                result = null,
                message = null,
            ),
            sideEffect = CutoutLabSideEffect.ExtractObject(
                photoId = currentState.photoId,
                image = image,
                prompt = prompt,
                options = currentState.options,
            ),
        )
    }

    private fun applyWork(
        currentState: CutoutLabUiState,
        event: CutoutLabEvent.WorkEvent,
    ): CutoutLabUiState = when (event) {
        is CutoutLabEvent.ImageLoaded -> currentState.copy(image = event.image)

        is CutoutLabEvent.PreparationFinished -> currentState.copy(
            isPreparing = false,
            preparation = event.preparation,
        )

        is CutoutLabEvent.PreparationFailed -> currentState.copy(
            isPreparing = false,
            message = "사진을 준비하지 못했어요",
        )

        is CutoutLabEvent.ObjectExtracted -> currentState.copy(
            isExtracting = false,
            foundPrompt = event.prompt,
            result = event.result,
        )

        is CutoutLabEvent.ObjectNotFound -> currentState.copy(
            isExtracting = false,
            message = "객체를 찾지 못했어요",
        )

        is CutoutLabEvent.ExtractionFailed -> currentState.copy(
            isExtracting = false,
            message = "객체를 추출하지 못했어요",
        )
    }
}
