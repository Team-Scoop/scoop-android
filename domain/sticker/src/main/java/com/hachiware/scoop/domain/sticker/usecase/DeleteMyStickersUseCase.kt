package com.hachiware.scoop.domain.sticker.usecase

import com.hachiware.scoop.data.sticker.repository.MyStickerRepository
import javax.inject.Inject

/** 나만의 스티커를 영구 삭제하는 유스케이스. */
class DeleteMyStickersUseCase @Inject constructor(private val repository: MyStickerRepository) {
    suspend operator fun invoke(ids: Set<String>) = repository.delete(ids = ids)
}
