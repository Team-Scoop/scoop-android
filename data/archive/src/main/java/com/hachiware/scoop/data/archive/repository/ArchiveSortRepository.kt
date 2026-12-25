package com.hachiware.scoop.data.archive.repository

import com.hachiware.scoop.data.archive.datasource.ArchiveSortLocalDataSource
import com.hachiware.scoop.data.archive.model.ArchiveSortOrdersModel

/** 보관함에서 고른 정렬 기준을 기기에 저장하고 조회하는 저장소 계약. */
interface ArchiveSortRepository {
    suspend fun getSortOrders(): ArchiveSortOrdersModel

    suspend fun saveStickerSortOrder(sortOrder: String)

    suspend fun saveTemplateSortOrder(sortOrder: String)
}

internal class DefaultArchiveSortRepository(
    private val localDataSource: ArchiveSortLocalDataSource,
) : ArchiveSortRepository {
    override suspend fun getSortOrders(): ArchiveSortOrdersModel = localDataSource.getSortOrders()

    override suspend fun saveStickerSortOrder(sortOrder: String) {
        localDataSource.saveStickerSortOrder(sortOrder = sortOrder)
    }

    override suspend fun saveTemplateSortOrder(sortOrder: String) {
        localDataSource.saveTemplateSortOrder(sortOrder = sortOrder)
    }
}
