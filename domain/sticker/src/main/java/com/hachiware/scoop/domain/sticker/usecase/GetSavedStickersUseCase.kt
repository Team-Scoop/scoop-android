package com.hachiware.scoop.domain.sticker.usecase

import com.hachiware.scoop.data.sticker.repository.SavedStickerRepository
import com.hachiware.scoop.domain.sticker.model.SavedSticker
import com.hachiware.scoop.domain.sticker.model.toSavedSticker
import javax.inject.Inject

/** 보관한 스티커를 보관한 시각 순서로 조회하는 유스케이스. */
class GetSavedStickersUseCase @Inject constructor(
    private val repository: SavedStickerRepository,
) {
    suspend operator fun invoke(oldestFirst: Boolean): List<SavedSticker> =
        repository.getSavedStickers(oldestFirst = oldestFirst).map { model -> model.toSavedSticker() }
}
