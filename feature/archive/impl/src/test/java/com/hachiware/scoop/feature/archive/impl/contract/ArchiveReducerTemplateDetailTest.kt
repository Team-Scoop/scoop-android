package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.domain.archive.model.ArchiveSortOrder
import com.hachiware.scoop.domain.archive.model.ArchiveSortOrders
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
                firstMood = "AESTHETIC",
                secondMood = "MINIMAL",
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
    fun reloadClosesDetailOfMissingTemplate() {
        val state = templateTab
            .reduce(event = ArchiveEvent.ItemClicked(list = ArchiveList.Template, key = "1"))
            .reduce(event = ArchiveEvent.TemplatesLoaded(templates = emptyList(), query = templateTab.templatesQuery))

        assertNull(state.openTemplateKey)
        assertTrue(state.isBottomBarVisible)
    }

    @Test
    fun templateDeletionRejectsEarlierResponseAndRefreshesOnlyTemplates() {
        val before = templateTab.templatesQuery
        val synced = templateTab
            .reduce(event = ArchiveEvent.ItemLongClicked(list = ArchiveList.Template, key = "1"))
            .reduce(event = ArchiveEvent.DeleteClicked(deletionId = 1))
            .reduce(event = ArchiveEvent.DeletionExpired(deletionId = 1))
            .reduce(event = ArchiveEvent.DeletionSynced(list = ArchiveList.Template, keys = setOf(element = "1")))
        val stale = ArchiveEvent.TemplatesLoaded(templates = templateTab.templates, query = before)

        assertTrue(synced.visibleKeys.isEmpty())
        assertEquals(synced, synced.reduce(event = stale))
        assertEquals(templateTab.savedStickersQuery, synced.savedStickersQuery)
        val reloaded = synced.reduce(event = stale.copy(query = synced.templatesQuery))
        assertEquals(templateTab.templates, reloaded.templates)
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
    fun templatesKeepServerOrderUntilNewOrderIsLoaded() {
        val recent = templateTab.copy(
            templates = listOf(
                template.copy(id = 3L),
                template.copy(id = 2L),
                template,
            ),
        )
        val frequent = recent.reduce(event = templateSortOrderChanged(sortOrder = recent.sortOrder.next()))
        val oldest = frequent.reduce(event = templateSortOrderChanged(sortOrder = frequent.sortOrder.next()))

        assertEquals(listOf("3", "2", "1"), recent.visibleKeys)
        assertEquals(listOf("3", "2", "1"), frequent.visibleKeys)
        assertEquals(listOf("3", "2", "1"), oldest.visibleKeys)
        assertFalse(oldest.isTemplatesOldestFirst)

        val stale = ArchiveEvent.TemplatesLoaded(templates = recent.templates, query = recent.templatesQuery)
        assertEquals(oldest, oldest.reduce(event = stale))
        val loaded = oldest.reduce(
            event = ArchiveEvent.TemplatesLoaded(
                templates = recent.templates.reversed(),
                query = oldest.templatesQuery,
            ),
        )
        assertEquals(listOf("1", "2", "3"), loaded.visibleKeys)
        assertTrue(loaded.isTemplatesOldestFirst)
        assertEquals(ArchiveSortOrder.Recent, oldest.stickerSortOrder)
        assertEquals(ArchiveSortOrder.Recent, oldest.sortOrder.next())
    }

    @Test
    fun loadedSortOrdersApplyToEachTab() {
        val state = templateTab.reduce(
            event = ArchiveEvent.SortOrdersLoaded(
                sortOrders = ArchiveSortOrders(
                    sticker = ArchiveSortOrder.Frequent,
                    template = ArchiveSortOrder.Oldest,
                ),
            ),
        )

        assertEquals(ArchiveSortOrder.Oldest, state.sortOrder)
        assertEquals(
            ArchiveSortOrder.Frequent,
            state.reduce(event = ArchiveEvent.TabClicked(tab = ArchiveTab.Sticker)).sortOrder,
        )
    }

    private fun templateSortOrderChanged(sortOrder: ArchiveSortOrder): ArchiveEvent =
        ArchiveEvent.SortOrderChanged(tab = ArchiveTab.Template, sortOrder = sortOrder)

    private fun ArchiveUiState.reduce(event: ArchiveEvent): ArchiveUiState =
        reducer.reduce(currentState = this, event = event).newState
}
