package com.hachiware.scoop.data.sticker.repository

import com.hachiware.scoop.data.sticker.datasource.SavedStickerLocalDataSource
import com.hachiware.scoop.data.sticker.model.SavedStickerModel

/** 보관한 스티커를 조회하는 저장소 계약. */
interface SavedStickerRepository {
    suspend fun getSavedStickers(): List<SavedStickerModel>
}

internal class DefaultSavedStickerRepository(
    private val localDataSource: SavedStickerLocalDataSource,
) : SavedStickerRepository {
    override suspend fun getSavedStickers(): List<SavedStickerModel> =
        localDataSource.getSavedStickers()
}
