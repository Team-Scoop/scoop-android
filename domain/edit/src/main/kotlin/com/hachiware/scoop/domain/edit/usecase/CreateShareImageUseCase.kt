package com.hachiware.scoop.domain.edit.usecase

import android.graphics.Bitmap
import com.hachiware.scoop.data.edit.repository.EditRepository
import javax.inject.Inject

/** 합성한 편집 결과를 갤러리에 남기지 않고 다른 앱에 넘길 수 있는 `content://` URI 문자열로 만든다. */
class CreateShareImageUseCase @Inject constructor(private val repository: EditRepository) {
    suspend operator fun invoke(image: Bitmap): String = repository.createShareImage(image = image)
}
