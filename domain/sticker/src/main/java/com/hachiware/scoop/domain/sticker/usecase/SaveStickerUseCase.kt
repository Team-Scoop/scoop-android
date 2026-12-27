package com.hachiware.scoop.domain.sticker.usecase

import com.hachiware.scoop.data.sticker.repository.SavedStickerRepository
import javax.inject.Inject

/** 스티커를 사용자 보관함에 저장한다. */
class SaveStickerUseCase @Inject constructor(
    private val repository: SavedStickerRepository,
) {
    suspend operator fun invoke(stickerId: Long) {
        repository.saveSticker(stickerId = stickerId)
    }
}
