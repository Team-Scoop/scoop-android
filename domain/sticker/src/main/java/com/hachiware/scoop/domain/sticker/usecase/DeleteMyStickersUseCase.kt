package com.hachiware.scoop.domain.sticker.usecase

import com.hachiware.scoop.data.sticker.repository.MyStickerRepository
import javax.inject.Inject

/** 나만의 스티커를 영구 삭제하고 지우지 못한 ID를 반환한다. */
class DeleteMyStickersUseCase @Inject constructor(private val repository: MyStickerRepository) {
    suspend operator fun invoke(ids: Set<String>): Set<String> = repository.delete(ids = ids)
}
