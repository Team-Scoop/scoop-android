package com.hachiware.scoop.data.sticker.repository

import com.hachiware.scoop.data.sticker.model.StickerItemModel
import com.hachiware.scoop.data.sticker.model.toStickerItemModel
import com.hachiware.scoop.data.sticker.remote.StickerApi
import javax.inject.Inject

/** 서버 스티커 카탈로그 목록을 조회하는 저장소 계약. */
interface StickerCatalogRepository {
    suspend fun getStickers(): List<StickerItemModel>
}

internal class DefaultStickerCatalogRepository @Inject constructor(
    private val stickerApi: StickerApi,
) : StickerCatalogRepository {
    override suspend fun getStickers(): List<StickerItemModel> =
        stickerApi.getStickers().map { response -> response.toStickerItemModel() }
}
