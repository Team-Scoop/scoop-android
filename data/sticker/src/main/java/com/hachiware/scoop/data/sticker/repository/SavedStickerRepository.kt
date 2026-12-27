package com.hachiware.scoop.data.sticker.repository

import com.hachiware.scoop.data.sticker.model.SavedStickerModel
import com.hachiware.scoop.data.sticker.model.toSavedStickerModel
import com.hachiware.scoop.data.sticker.remote.InventoryStickerApi
import com.hachiware.scoop.data.sticker.remote.StickerSaveRequest

private const val LatestSort = "LATEST"
private const val OldestSort = "OLDEST"

/** 보관한 스티커를 조회하고 보관함에서 빼는 저장소 계약. */
interface SavedStickerRepository {
    /** 보관한 시각 순서로 반환한다. [oldestFirst]가 `false`면 최근에 보관한 것이 앞에 온다. */
    suspend fun getSavedStickers(oldestFirst: Boolean): List<SavedStickerModel>

    suspend fun isStickerSaved(stickerId: Long): Boolean

    suspend fun saveSticker(stickerId: Long)

    suspend fun removeSavedStickers(ids: Set<Long>)
}

internal class DefaultSavedStickerRepository(
    private val inventoryStickerApi: InventoryStickerApi,
) : SavedStickerRepository {
    override suspend fun getSavedStickers(oldestFirst: Boolean): List<SavedStickerModel> =
        inventoryStickerApi.getStickers(sort = if (oldestFirst) OldestSort else LatestSort)
            .map { response -> response.toSavedStickerModel() }

    override suspend fun isStickerSaved(stickerId: Long): Boolean =
        inventoryStickerApi.isStickerSaved(stickerId = stickerId).saved

    override suspend fun saveSticker(stickerId: Long) {
        inventoryStickerApi.saveSticker(
            request = StickerSaveRequest(stickerId = stickerId),
        )
    }

    override suspend fun removeSavedStickers(ids: Set<Long>) {
        if (ids.isEmpty()) return
        inventoryStickerApi.removeStickers(ids = ids.joinToString(separator = ","))
    }
}
