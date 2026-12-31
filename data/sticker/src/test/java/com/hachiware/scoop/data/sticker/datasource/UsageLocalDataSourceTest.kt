package com.hachiware.scoop.data.sticker.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.hachiware.scoop.data.sticker.model.UsageCountsModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class UsageLocalDataSourceTest {
    private val dataStore = InMemoryDataStore()
    private val dataSource = DefaultUsageLocalDataSource(dataStore = dataStore)

    @Test
    fun countsAreEmptyBeforeAnyUsage() = runBlocking {
        assertEquals(UsageCountsModel(), dataSource.usageCounts.first())
    }

    @Test
    fun countsAccumulatePerId() = runBlocking {
        increment(catalogStickerIds = setOf(element = 1L))
        increment(catalogStickerIds = setOf(1L, 2L), templateIds = setOf(element = 1L))
        increment(catalogStickerIds = setOf(1L, 2L), templateIds = setOf(element = 1L))

        assertEquals(
            UsageCountsModel(
                catalogStickers = mapOf(1L to 3, 2L to 2),
                templates = mapOf(pair = 1L to 2),
            ),
            dataSource.usageCounts.first(),
        )
    }

    @Test
    fun sameIdInDifferentKindsIsCountedSeparately() = runBlocking {
        increment(myStickerIds = setOf(element = "1"))
        increment(catalogStickerIds = setOf(element = 1L))
        increment(catalogStickerIds = setOf(element = 1L))

        assertEquals(
            UsageCountsModel(catalogStickers = mapOf(pair = 1L to 2), myStickers = mapOf(pair = "1" to 1)),
            dataSource.usageCounts.first(),
        )
    }

    private suspend fun increment(
        catalogStickerIds: Set<Long> = emptySet(),
        myStickerIds: Set<String> = emptySet(),
        templateIds: Set<Long> = emptySet(),
    ) = dataSource.increment(
        catalogStickerIds = catalogStickerIds,
        myStickerIds = myStickerIds,
        templateIds = templateIds,
    )
}

/** Windows의 단위 테스트에서는 DataStore가 기존 파일을 덮어쓰지 못해 메모리에 담는다. */
private class InMemoryDataStore : DataStore<Preferences> {
    override val data = MutableStateFlow(value = emptyPreferences())

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        transform(data.value).also { updated -> data.value = updated }
}
