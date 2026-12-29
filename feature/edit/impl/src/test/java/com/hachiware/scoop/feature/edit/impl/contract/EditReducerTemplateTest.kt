package com.hachiware.scoop.feature.edit.impl.contract

import com.hachiware.scoop.domain.edit.model.StickerPlacement
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.domain.template.model.HomeTemplate
import com.hachiware.scoop.domain.template.model.MoodTemplatesGroup
import com.hachiware.scoop.domain.template.model.TemplateMood
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EditReducerTemplateTest {
    private val reducer = EditReducer()

    private val placements = listOf("a", "b", "a").mapIndexed { index, key ->
        StickerPlacement(
            stickerKey = key,
            transform = StickerTransform(
                centerX = 0.1f * index,
                centerY = 0.2f * index,
                scale = 0.5f,
                rotationDegrees = 15f,
            ),
        )
    }

    private fun EditUiState.after(event: EditEvent): EditUiState =
        reducer.reduce(currentState = this, event = event).newState

    private fun EditUiState.applying(templateId: Long): EditUiState =
        after(event = EditEvent.TemplateToolClicked)
            .after(event = EditEvent.TemplateClicked(templateId = templateId))

    private fun ready(templateId: Long) =
        EditEvent.TemplateStickersReady(templateId = templateId, stickers = placements)

    @Test
    fun savedTemplatesAreVisibleOnlyInTemplateMode() {
        val template = EditUiState().after(event = EditEvent.TemplateToolClicked)

        assertTrue(template.isSavedTemplatesVisible)
        assertFalse(template.after(event = EditEvent.CanvasTapped).isSavedTemplatesVisible)
        assertFalse(template.after(event = EditEvent.BackClicked).isSavedTemplatesVisible)
    }

    @Test
    fun switchingTemplateTabChangesWhichListLoads() {
        val saved = EditUiState().after(event = EditEvent.TemplateToolClicked)
        val mood = saved.after(event = EditEvent.TemplateMoodClicked(mood = TemplateMood.TRAVEL))
        val savedAgain = mood.after(event = EditEvent.TemplateMoodClicked(mood = null))

        assertFalse(saved.isMoodTemplatesVisible)
        assertTrue(mood.isMoodTemplatesVisible)
        assertFalse(mood.isSavedTemplatesVisible)
        assertTrue(savedAgain.isSavedTemplatesVisible)
        assertFalse(mood.after(event = EditEvent.CanvasTapped).isMoodTemplatesVisible)
    }

    @Test
    fun unknownMoodIsDropped() {
        val template = HomeTemplate(
            id = 1L,
            name = "여행",
            templateMood = TemplateMood.TRAVEL,
            rawTemplateMood = "TRAVEL",
            templateUrl = "",
        )
        val loaded = EditUiState().after(
            event = EditEvent.MoodTemplatesLoaded(
                groups = listOf(
                    MoodTemplatesGroup(
                        templateMood = TemplateMood.TRAVEL,
                        rawTemplateMood = "TRAVEL",
                        templates = listOf(element = template),
                    ),
                    MoodTemplatesGroup(templateMood = null, rawTemplateMood = "NEW", templates = emptyList()),
                ),
            ),
        )

        assertEquals(mapOf(pair = TemplateMood.TRAVEL to listOf(element = template)), loaded.moodTemplates)
    }

    @Test
    fun templateReplacesAllStickersAndUndoesAtOnce() {
        val before = EditUiState().after(event = EditEvent.StickerAdded(stickerKey = "mine"))
        val applied = before.applying(templateId = 1L).after(event = ready(templateId = 1L))

        assertEquals(
            placements,
            applied.stickers.map { sticker ->
                StickerPlacement(stickerKey = sticker.stickerKey, transform = sticker.transform)
            },
        )
        assertEquals(3, applied.stickers.map { sticker -> sticker.id }.distinct().size)
        assertNull(applied.selectedStickerId)
        assertNull(applied.applyingTemplateId)
        assertEquals(before.stickers, applied.after(event = EditEvent.UndoClicked).stickers)
    }

    @Test
    fun repeatedClickOnApplyingTemplateLoadsOnce() {
        val applying = EditUiState().applying(templateId = 1L)
        val repeated = reducer.reduce(
            currentState = applying,
            event = EditEvent.TemplateClicked(templateId = 1L),
        )

        assertTrue(repeated.sideEffects.isEmpty())
    }

    @Test
    fun outdatedResultIsIgnored() {
        val switched = EditUiState().applying(templateId = 1L)
            .after(event = EditEvent.TemplateClicked(templateId = 2L))
        val closed = EditUiState().applying(templateId = 1L).after(event = EditEvent.CanvasTapped)

        assertEquals(switched, switched.after(event = ready(templateId = 1L)))
        assertEquals(closed, closed.after(event = ready(templateId = 1L)))
    }

    @Test
    fun undoWhileApplyingCancelsTemplateAndKeepsRedo() {
        val applying = EditUiState().after(event = EditEvent.StickerAdded(stickerKey = "mine"))
            .applying(templateId = 1L)
        val undone = reducer.reduce(currentState = applying, event = EditEvent.UndoClicked)
        val late = undone.newState.after(event = ready(templateId = 1L))

        assertEquals(listOf(element = EditSideEffect.CancelTemplateStickers), undone.sideEffects)
        assertTrue(late.history.canRedo)
        assertEquals(applying.stickers, late.after(event = EditEvent.RedoClicked).stickers)
    }

    @Test
    fun closingPanelCancelsTemplateDownload() {
        val applying = EditUiState().applying(templateId = 1L)

        listOf(EditEvent.CanvasTapped, EditEvent.BackClicked).forEach { event ->
            assertEquals(
                listOf(element = EditSideEffect.CancelTemplateStickers),
                reducer.reduce(currentState = applying, event = event).sideEffects,
            )
        }
    }

    @Test
    fun failedTemplateKeepsStickersAndCanBeClickedAgain() {
        val before = EditUiState().after(event = EditEvent.StickerAdded(stickerKey = "mine"))
        val failed = before.applying(templateId = 1L)
            .after(event = EditEvent.TemplateApplyFailed(templateId = 1L))
        val retried = reducer.reduce(
            currentState = failed,
            event = EditEvent.TemplateClicked(templateId = 1L),
        )

        assertEquals(before.stickers, failed.stickers)
        assertEquals(listOf(element = EditSideEffect.LoadTemplateStickers(templateId = 1L)), retried.sideEffects)
    }
}
