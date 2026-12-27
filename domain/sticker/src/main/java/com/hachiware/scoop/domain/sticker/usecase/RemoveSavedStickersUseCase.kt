package com.hachiware.scoop.domain.sticker.usecase

import com.hachiware.scoop.data.sticker.repository.SavedStickerRepository
import javax.inject.Inject

/** 보관한 스티커를 보관함에서 빼는 유스케이스. */
class RemoveSavedStickersUseCase @Inject constructor(
    private val repository: SavedStickerRepository,
) {
    suspend operator fun invoke(ids: Set<Long>) {
        repository.removeSavedStickers(ids = ids)
    }
}
