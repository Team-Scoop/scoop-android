package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.domain.archive.model.ArchiveSortOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArchiveReducerSortSheetTest {
    private val reducer = ArchiveReducer()
    private val closed = ArchiveUiState(selectedTab = ArchiveTab.Template)
    private val opened = closed.reduce(event = ArchiveEvent.SortClicked)

    @Test
    fun sortClickOpensSheetWithoutChangingOrder() {
        assertTrue(opened.isSortSheetVisible)
        assertEquals(closed, opened.copy(isSortSheetVisible = false))
    }

    @Test
    fun choosingOrderAppliesItToTabAndClosesSheet() {
        val chosen = opened.reduce(
            event = ArchiveEvent.SortOrderChanged(
                tab = ArchiveTab.Template,
                sortOrder = ArchiveSortOrder.Frequent,
            ),
        )

        assertEquals(closed.copy(templateSortOrder = ArchiveSortOrder.Frequent), chosen)
    }

    @Test
    fun dismissClosesSheetAndKeepsOrder() {
        assertEquals(closed, opened.reduce(event = ArchiveEvent.SortDismissed))
    }

    private fun ArchiveUiState.reduce(event: ArchiveEvent): ArchiveUiState =
        reducer.reduce(currentState = this, event = event).newState
}
