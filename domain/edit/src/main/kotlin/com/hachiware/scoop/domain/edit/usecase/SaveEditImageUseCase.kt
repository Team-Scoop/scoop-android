package com.hachiware.scoop.domain.edit.usecase

import android.graphics.Bitmap
import com.hachiware.scoop.data.edit.repository.EditRepository
import javax.inject.Inject

// TODO: 도메인과 저장소 계약에 플랫폼 타입인 Bitmap이 드러나고, 유스케이스는 값을 그대로 넘기기만 한다.
//  스티커 에셋을 :core:resource로 옮긴 뒤 합성을 데이터 레이어로 내리고, 사진 URI와 스티커 목록을 받도록 바꾸는 것을 고려한다.
class SaveEditImageUseCase @Inject constructor(private val repository: EditRepository) {
    suspend operator fun invoke(image: Bitmap): String = repository.saveImage(image = image)
}
