package com.hachiware.scoop.data.archive.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.hachiware.scoop.data.archive.model.ArchiveSortOrdersModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ArchiveSortLocalDataSourceTest {
    private val dataStore = InMemoryDataStore()

    @Test
    fun sortOrdersAreSavedPerTab() = runBlocking {
        val dataSource = DefaultArchiveSortLocalDataSource(dataStore = dataStore)
        assertEquals(ArchiveSortOrdersModel(sticker = null, template = null), dataSource.getSortOrders())

        dataSource.saveStickerSortOrder(sortOrder = "oldest")
        assertEquals(ArchiveSortOrdersModel(sticker = "oldest", template = null), dataSource.getSortOrders())

        dataSource.saveTemplateSortOrder(sortOrder = "frequent")
        val reopened = DefaultArchiveSortLocalDataSource(dataStore = dataStore)
        assertEquals(ArchiveSortOrdersModel(sticker = "oldest", template = "frequent"), reopened.getSortOrders())
    }
}

/** Windows의 단위 테스트에서는 DataStore가 기존 파일을 덮어쓰지 못해 메모리에 담는다. */
private class InMemoryDataStore : DataStore<Preferences> {
    override val data = MutableStateFlow(value = emptyPreferences())

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        transform(data.value).also { updated -> data.value = updated }
}
