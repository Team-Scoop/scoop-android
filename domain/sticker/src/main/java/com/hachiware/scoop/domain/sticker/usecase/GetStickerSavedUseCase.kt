package com.hachiware.scoop.domain.sticker.usecase

import com.hachiware.scoop.data.sticker.repository.SavedStickerRepository
import javax.inject.Inject

/** 특정 스티커가 사용자 보관함에 저장되어 있는지 조회한다. */
class GetStickerSavedUseCase @Inject constructor(
    private val repository: SavedStickerRepository,
) {
    suspend operator fun invoke(stickerId: Long): Boolean =
        repository.isStickerSaved(stickerId = stickerId)
}
