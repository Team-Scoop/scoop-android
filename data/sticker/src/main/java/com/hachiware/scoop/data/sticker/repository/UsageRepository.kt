package com.hachiware.scoop.data.sticker.repository

import com.hachiware.scoop.data.sticker.datasource.UsageLocalDataSource
import com.hachiware.scoop.data.sticker.model.UsageCountsModel
import kotlinx.coroutines.flow.Flow

/** 이 기기에서 스티커와 템플릿을 사용한 횟수를 세는 저장소 계약. */
interface UsageRepository {
    val usageCounts: Flow<UsageCountsModel>

    /** 넘긴 ID의 횟수를 한 번에 1씩 늘린다. */
    suspend fun recordUsage(
        catalogStickerIds: Set<Long> = emptySet(),
        myStickerIds: Set<String> = emptySet(),
        templateIds: Set<Long> = emptySet(),
    )
}

internal class DefaultUsageRepository(
    private val localDataSource: UsageLocalDataSource,
) : UsageRepository {
    override val usageCounts: Flow<UsageCountsModel> = localDataSource.usageCounts

    override suspend fun recordUsage(
        catalogStickerIds: Set<Long>,
        myStickerIds: Set<String>,
        templateIds: Set<Long>,
    ) {
        localDataSource.increment(
            catalogStickerIds = catalogStickerIds,
            myStickerIds = myStickerIds,
            templateIds = templateIds,
        )
    }
}
