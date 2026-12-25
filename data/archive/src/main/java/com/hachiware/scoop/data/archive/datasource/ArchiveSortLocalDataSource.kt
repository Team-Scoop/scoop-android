package com.hachiware.scoop.data.archive.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.hachiware.scoop.data.archive.model.ArchiveSortOrdersModel
import kotlinx.coroutines.flow.first

private val StickerSortOrderKey = stringPreferencesKey(name = "archive_sticker_sort_order")
private val TemplateSortOrderKey = stringPreferencesKey(name = "archive_template_sort_order")

interface ArchiveSortLocalDataSource {
    suspend fun getSortOrders(): ArchiveSortOrdersModel

    suspend fun saveStickerSortOrder(sortOrder: String)

    suspend fun saveTemplateSortOrder(sortOrder: String)
}

internal class DefaultArchiveSortLocalDataSource(
    private val dataStore: DataStore<Preferences>,
) : ArchiveSortLocalDataSource {
    override suspend fun getSortOrders(): ArchiveSortOrdersModel {
        val preferences = dataStore.data.first()
        return ArchiveSortOrdersModel(
            sticker = preferences[StickerSortOrderKey],
            template = preferences[TemplateSortOrderKey],
        )
    }

    override suspend fun saveStickerSortOrder(sortOrder: String) {
        dataStore.edit { preferences -> preferences[StickerSortOrderKey] = sortOrder }
    }

    override suspend fun saveTemplateSortOrder(sortOrder: String) {
        dataStore.edit { preferences -> preferences[TemplateSortOrderKey] = sortOrder }
    }
}
