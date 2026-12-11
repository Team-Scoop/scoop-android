package com.hachiware.scoop.domain.edit.usecase

import android.graphics.Bitmap
import com.hachiware.scoop.data.edit.repository.EditRepository
import javax.inject.Inject

class CreateShareImageUseCase @Inject constructor(private val repository: EditRepository) {
    suspend operator fun invoke(image: Bitmap): String = repository.createShareImage(image = image)
}
