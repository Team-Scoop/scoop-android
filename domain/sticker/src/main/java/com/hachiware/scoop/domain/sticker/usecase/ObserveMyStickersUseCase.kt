package com.hachiware.scoop.domain.sticker.usecase

import com.hachiware.scoop.data.sticker.repository.MyStickerRepository
import com.hachiware.scoop.domain.sticker.model.MySticker
import com.hachiware.scoop.domain.sticker.model.toMySticker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveMyStickersUseCase @Inject constructor(private val repository: MyStickerRepository) {
    operator fun invoke(): Flow<List<MySticker>> = repository.stickers
        .map { models -> models.map { model -> model.toMySticker() } }
}
