package com.hachiware.scoop.feature.intake.demo.lab.contract

import android.graphics.Bitmap
import com.hachiware.scoop.feature.intake.demo.lab.BackdropKind
import com.hachiware.scoop.feature.intake.demo.lab.CutoutMethod
import com.hachiware.scoop.feature.intake.demo.lab.CutoutOptions
import com.hachiware.scoop.feature.intake.demo.lab.CutoutResult
import com.hachiware.scoop.feature.intake.demo.lab.CutoutSource
import com.hachiware.scoop.feature.intake.demo.lab.DragJudgement
import com.hachiware.scoop.feature.intake.demo.lab.DragPath
import com.hachiware.scoop.feature.intake.demo.lab.DragShape
import com.hachiware.scoop.feature.intake.demo.lab.Mask
import com.hachiware.scoop.feature.intake.demo.lab.PixelRect
import com.hachiware.scoop.feature.intake.demo.lab.Preparation
import com.hachiware.scoop.feature.intake.demo.lab.Prompt
import com.hachiware.scoop.feature.intake.demo.lab.PromptPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import sun.misc.Unsafe

class CutoutLabReducerTest {
    private val reducer = CutoutLabReducer()
    private val image = fakeBitmap()
    private val points = listOf(PromptPoint(x = 0.1f, y = 0.1f), PromptPoint(x = 0.9f, y = 0.9f))
    private val ready = CutoutLabUiState(imageUris = listOf("a", "b"), photoId = 1, image = image)

    @Test
    fun changingPhotoKeepsOptionsAndViewButClearsTheRest() {
        val options = CutoutOptions(method = CutoutMethod.Model)
        val state = ready.copy(
            prompt = Prompt.Paint(points = points),
            result = result(),
            options = options,
            view = LabView.Cutout,
            message = "message",
        )

        val changed = reducer.reduce(
            currentState = state,
            event = CutoutLabEvent.IndexChanged(index = 1),
        )

        assertEquals(
            CutoutLabUiState(
                imageUris = state.imageUris,
                index = 1,
                photoId = 2,
                isPreparing = true,
                options = options,
                view = LabView.Cutout,
            ),
            changed.newState,
        )
        assertEquals(
            listOf(
                element = CutoutLabSideEffect.PrepareImage(
                    photoId = 2,
                    imageUri = "b",
                    method = CutoutMethod.Model,
                ),
            ),
            changed.sideEffects,
        )
    }

    @Test
    fun missingPhotosAreIgnored() {
        assertIgnored(state = ready, event = CutoutLabEvent.ImagesPicked(imageUris = emptyList()))
        assertIgnored(state = ready, event = CutoutLabEvent.IndexChanged(index = 2))
        assertIgnored(state = ready, event = CutoutLabEvent.IndexChanged(index = -1))
    }

    @Test
    fun resultsOfThePreviousPhotoAreIgnored() {
        val preparing = CutoutLabUiState(imageUris = listOf("a", "b"), photoId = 2, isPreparing = true)
        val lateEvents = listOf(
            CutoutLabEvent.ImageLoaded(photoId = 1, image = image),
            CutoutLabEvent.PreparationFinished(photoId = 1, preparation = preparation()),
            CutoutLabEvent.PreparationFailed(photoId = 1),
            CutoutLabEvent.ObjectExtracted(
                photoId = 1,
                prompt = Prompt.Paint(points = points),
                result = result(),
            ),
            CutoutLabEvent.ObjectNotFound(photoId = 1),
            CutoutLabEvent.ExtractionFailed(photoId = 1),
        )

        lateEvents.forEach { assertIgnored(state = preparing, event = it) }
    }

    @Test
    fun selectionIsIgnoredUntilThePhotoIsReady() {
        val tap = CutoutLabEvent.Tapped(point = points.first())

        assertIgnored(state = CutoutLabUiState(), event = tap)
        assertIgnored(state = ready.copy(isPreparing = true), event = tap)
        assertIgnored(state = ready.copy(isExtracting = true), event = tap)
    }

    @Test
    fun dragIsLoggedAndExtractedAsJudged() {
        val judgement = judgement(shape = DragShape.Paint)

        val dragged = reducer.reduce(
            currentState = ready,
            event = CutoutLabEvent.Dragged(path = DragPath(points = points, judgement = judgement)),
        )

        assertTrue(dragged.newState.isExtracting)
        assertEquals(judgement, dragged.newState.dragJudgement)
        assertEquals(
            listOf(
                CutoutLabSideEffect.LogDragJudgement(judgement = judgement),
                extraction(prompt = Prompt.Paint(points = points)),
            ),
            dragged.sideEffects,
        )
    }

    @Test
    fun optionsApplyToTheCurrentPromptOnlyIfItExists() {
        val options = CutoutOptions(isRefineEnabled = false)
        val event = CutoutLabEvent.OptionsChanged(options = options)

        val beforeSelection = reducer.reduce(currentState = ready, event = event)
        assertEquals(ready.copy(options = options), beforeSelection.newState)
        assertTrue(beforeSelection.sideEffects.isEmpty())

        val tap = Prompt.Tap(point = points.first())
        val afterSelection = reducer.reduce(currentState = ready.copy(prompt = tap), event = event)
        assertEquals(
            listOf(element = extraction(prompt = tap, options = options)),
            afterSelection.sideEffects,
        )
        assertIgnored(state = ready.copy(prompt = tap, isExtracting = true), event = event)
    }

    @Test
    fun failedExtractionCanBeTriedAgain() {
        val lasso = Prompt.Lasso(points = points)
        val extracting = ready.copy(prompt = lasso, isExtracting = true)
        val failures = listOf(
            CutoutLabEvent.ObjectNotFound(photoId = 1),
            CutoutLabEvent.ExtractionFailed(photoId = 1),
        )

        failures.forEach { event ->
            val failed = reducer.reduce(currentState = extracting, event = event).newState
            assertFalse(failed.isBusy)
            assertNull(failed.result)
            assertTrue(failed.message != null)
            assertEquals(lasso, failed.prompt)
        }
    }

    private fun assertIgnored(state: CutoutLabUiState, event: CutoutLabEvent) {
        val ignored = reducer.reduce(currentState = state, event = event)
        assertSame(state, ignored.newState)
        assertTrue(ignored.sideEffects.isEmpty())
    }

    private fun extraction(
        prompt: Prompt,
        options: CutoutOptions = CutoutOptions(),
    ) = CutoutLabSideEffect.ExtractObject(
        photoId = 1,
        image = image,
        prompt = prompt,
        options = options,
    )

    private fun judgement(shape: DragShape) = DragJudgement(
        shape = shape,
        isAmbiguous = false,
        gapRatio = 0f,
        fillRatio = 1f,
        roundness = 1f,
    )

    private fun preparation() = Preparation(backdropKind = BackdropKind.Solid, times = emptyList())

    private fun result(): CutoutResult {
        val mask = Mask(width = 1, height = 1, values = floatArrayOf(1f))
        return CutoutResult(
            source = CutoutSource.Color,
            coarseMask = mask,
            finalMask = mask,
            bounds = PixelRect(left = 0, top = 0, right = 1, bottom = 1),
            crop = null,
            agreement = null,
            cutout = image,
            times = emptyList(),
        )
    }

    /** 단위 테스트에서는 Bitmap을 만들 수 없어, 내용을 읽지 않는 빈 객체로 대신한다. */
    private fun fakeBitmap(): Bitmap {
        val unsafe = Unsafe::class.java.getDeclaredField("theUnsafe")
            .apply { isAccessible = true }
            .get(null) as Unsafe
        return unsafe.allocateInstance(Bitmap::class.java) as Bitmap
    }
}
