package com.hachiware.scoop.data.sticker.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.hachiware.scoop.data.sticker.model.UsageCountsModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

// 접두사 뒤에 ID를 붙여 항목마다 따로 저장한다. 바꾸면 이미 센 횟수를 잃는다.
private const val CatalogStickerKeyPrefix = "usage_catalog_sticker_"
private const val MyStickerKeyPrefix = "usage_my_sticker_"
private const val TemplateKeyPrefix = "usage_template_"

interface UsageLocalDataSource {
    val usageCounts: Flow<UsageCountsModel>

    /** 넘긴 ID의 횟수를 한 번에 1씩 늘린다. */
    suspend fun increment(catalogStickerIds: Set<Long>, myStickerIds: Set<String>, templateIds: Set<Long>)
}

internal class DefaultUsageLocalDataSource(
    private val dataStore: DataStore<Preferences>,
) : UsageLocalDataSource {
    override val usageCounts: Flow<UsageCountsModel> = dataStore.data
        .map { preferences ->
            UsageCountsModel(
                catalogStickers = preferences.countsByLongId(prefix = CatalogStickerKeyPrefix),
                myStickers = preferences.countsById(prefix = MyStickerKeyPrefix),
                templates = preferences.countsByLongId(prefix = TemplateKeyPrefix),
            )
        }
        .distinctUntilChanged()

    override suspend fun increment(
        catalogStickerIds: Set<Long>,
        myStickerIds: Set<String>,
        templateIds: Set<Long>,
    ) {
        dataStore.edit { preferences ->
            catalogStickerIds.forEach { id -> preferences.increment(name = "$CatalogStickerKeyPrefix$id") }
            myStickerIds.forEach { id -> preferences.increment(name = "$MyStickerKeyPrefix$id") }
            templateIds.forEach { id -> preferences.increment(name = "$TemplateKeyPrefix$id") }
        }
    }

    private fun MutablePreferences.increment(name: String) {
        val key = intPreferencesKey(name = name)
        this[key] = (this[key] ?: 0) + 1
    }

    private fun Preferences.countsById(prefix: String): Map<String, Int> = buildMap {
        asMap().forEach { (key, value) ->
            if (key.name.startsWith(prefix = prefix) && value is Int) {
                put(key = key.name.removePrefix(prefix = prefix), value = value)
            }
        }
    }

    private fun Preferences.countsByLongId(prefix: String): Map<Long, Int> =
        countsById(prefix = prefix).mapKeys { (id, _) -> id.toLong() }
}
