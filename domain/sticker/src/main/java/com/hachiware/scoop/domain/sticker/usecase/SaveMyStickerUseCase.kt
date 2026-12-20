package com.hachiware.scoop.domain.sticker.usecase

import android.graphics.Bitmap
import com.hachiware.scoop.data.sticker.repository.MyStickerRepository
import javax.inject.Inject

class SaveMyStickerUseCase @Inject constructor(private val repository: MyStickerRepository) {
    suspend operator fun invoke(id: String, image: Bitmap) = repository.save(id = id, image = image)
}
