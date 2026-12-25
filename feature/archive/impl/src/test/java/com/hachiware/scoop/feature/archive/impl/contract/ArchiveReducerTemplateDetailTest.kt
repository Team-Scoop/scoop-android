package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.domain.template.model.ArchivedTemplate
import com.hachiware.scoop.domain.template.model.ArchivedTemplateSticker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArchiveReducerTemplateDetailTest {
    private val reducer = ArchiveReducer()
    private val template = ArchivedTemplate(
        id = 1L,
        name = "템플릿",
        mood = "MINIMAL",
        imageUrl = "",
        savedAtMillis = 1L,
    )
    private val templateTab =
        ArchiveUiState(selectedTab = ArchiveTab.Template, templates = listOf(element = template))

    @Test
    fun clickingTemplateOpensDetailAndHidesBottomBar() {
        val state = templateTab.reduce(
            event = ArchiveEvent.ItemClicked(
                list = ArchiveList.Template,
                key = "1"
            )
        )

        assertEquals(template, state.openTemplate)
        assertFalse(state.isBottomBarVisible)
    }

    @Test
    fun clickingTemplateInSelectionModeOnlyTogglesSelection() {
        val state = templateTab
            .reduce(event = ArchiveEvent.ItemLongClicked(list = ArchiveList.Template, key = "1"))
            .reduce(event = ArchiveEvent.ItemClicked(list = ArchiveList.Template, key = "1"))

        assertTrue(state.selectedKeys.isEmpty())
        assertNull(state.openTemplate)
    }

    @Test
    fun closingDetailKeepsLoadedStickers() {
        val stickers = listOf(
            element = ArchivedTemplateSticker(
                id = 1L,
                name = "스티커",
                mood = "MINIMAL",
                imageUrl = ""
            ),
        )
        val state = templateTab
            .reduce(event = ArchiveEvent.ItemClicked(list = ArchiveList.Template, key = "1"))
            .reduce(
                event = ArchiveEvent.TemplateStickersLoaded(
                    templateKey = "1",
                    stickers = stickers
                )
            )
            .reduce(event = ArchiveEvent.TemplateDetailClosed)

        assertNull(state.openTemplate)
        assertTrue(state.isBottomBarVisible)
        assertEquals(stickers, state.templateStickers["1"])
    }

    @Test
    fun clickFromInactiveListIsIgnored() {
        val state = templateTab
            .reduce(event = ArchiveEvent.ItemClicked(list = ArchiveList.MySticker, key = "1"))
            .reduce(
                event = ArchiveEvent.ItemLongClicked(
                    list = ArchiveList.SavedSticker,
                    key = "1"
                )
            )

        assertEquals(templateTab, state)
    }

    @Test
    fun sortClickReordersTemplatesBySavedTimeOnly() {
        val recent = templateTab.copy(
            templates = listOf(
                template,
                template.copy(id = 3L, savedAtMillis = 3L),
                template.copy(id = 2L, savedAtMillis = 2L),
            ),
        )
        val frequent = recent.reduce(event = ArchiveEvent.SortClicked)
        val oldest = frequent.reduce(event = ArchiveEvent.SortClicked)

        assertEquals(listOf("3", "2", "1"), recent.visibleKeys)
        assertEquals(listOf("3", "2", "1"), frequent.visibleKeys)
        assertEquals(listOf("1", "2", "3"), oldest.visibleKeys)
        assertEquals(ArchiveSortOrder.Recent, oldest.stickerSortOrder)
    }

    private fun ArchiveUiState.reduce(event: ArchiveEvent): ArchiveUiState =
        reducer.reduce(currentState = this, event = event).newState
}
