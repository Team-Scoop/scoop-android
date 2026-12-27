package com.hachiware.scoop.domain.sticker.usecase

import com.hachiware.scoop.data.sticker.repository.StickerCatalogRepository
import com.hachiware.scoop.domain.sticker.model.StickerItem
import com.hachiware.scoop.domain.sticker.model.toStickerItem
import javax.inject.Inject

/** 서버에 등록된 전체 카탈로그 스티커 목록을 조회한다. */
class GetStickersUseCase @Inject constructor(
    private val repository: StickerCatalogRepository,
) {
    suspend operator fun invoke(): List<StickerItem> =
        repository.getStickers().map { model -> model.toStickerItem() }
}
