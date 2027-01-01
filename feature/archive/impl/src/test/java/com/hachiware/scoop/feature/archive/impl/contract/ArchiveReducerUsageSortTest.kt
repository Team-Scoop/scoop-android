package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.domain.archive.model.ArchiveSortOrder
import com.hachiware.scoop.domain.sticker.model.MySticker
import com.hachiware.scoop.domain.sticker.model.SavedSticker
import com.hachiware.scoop.domain.sticker.model.UsageCounts
import com.hachiware.scoop.domain.template.model.ArchivedTemplate
import org.junit.Assert.assertEquals
import org.junit.Test

class ArchiveReducerUsageSortTest {
    // 목록마다 횟수가 다른 항목을 두어, 다른 목록의 횟수로 정렬하면 순서가 달라지게 한다.
    private val state = ArchiveReducer().reduce(
        currentState = ArchiveUiState(
            stickerSortOrder = ArchiveSortOrder.Frequent,
            templateSortOrder = ArchiveSortOrder.Frequent,
            savedStickers = listOf(4L, 3L, 2L, 1L).map { id ->
                SavedSticker(id = id, name = "", firstMood = "", secondMood = "", imageUrl = "")
            },
            myStickers = listOf(1L, 2L, 3L, 4L).map { id ->
                MySticker(id = "$id", imagePath = "", width = 1, height = 1, savedAtMillis = id)
            },
            templates = listOf(4L, 3L, 2L, 1L).map { id ->
                ArchivedTemplate(id = id, name = "", mood = "", imageUrl = "")
            },
        ),
        event = ArchiveEvent.UsageCountsChanged(
            usageCounts = UsageCounts(
                catalogStickers = mapOf(1L to 5, 3L to 2),
                myStickers = mapOf("2" to 1),
                templates = mapOf(1L to 1, 2L to 3),
            ),
        ),
    ).newState

    @Test
    fun frequentOrderUsesCountsOfEachListAndFallsBackToRecent() {
        assertEquals(listOf("1", "3", "4", "2"), state.visibleKeys)
        assertEquals(
            listOf("2", "4", "3", "1"),
            state.copy(stickerFilter = ArchiveStickerFilter.Mine).visibleKeys,
        )
        assertEquals(
            listOf("2", "1", "4", "3"),
            state.copy(selectedTab = ArchiveTab.Template).visibleKeys,
        )
    }

    @Test
    fun frequentOrderKeepsRecentFirstTiesWhileOldestResponseIsCached() {
        val cached = state.copy(
            savedStickers = state.savedStickers.reversed(),
            isSavedStickersOldestFirst = true,
            templates = state.templates.reversed(),
            isTemplatesOldestFirst = true,
        )

        assertEquals(state.shownSavedStickers, cached.shownSavedStickers)
        assertEquals(state.shownTemplates, cached.shownTemplates)
    }

    @Test
    fun usageCountsDoNotAffectRecentOrder() {
        val recent = state.copy(stickerSortOrder = ArchiveSortOrder.Recent)

        assertEquals(listOf("4", "3", "2", "1"), recent.visibleKeys)
        assertEquals(
            listOf("4", "3", "2", "1"),
            recent.copy(stickerFilter = ArchiveStickerFilter.Mine).visibleKeys,
        )
    }
}
