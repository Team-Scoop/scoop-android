package com.hachiware.scoop.domain.edit.usecase

import android.graphics.Bitmap
import com.hachiware.scoop.data.edit.repository.EditRepository
import javax.inject.Inject

/** 합성한 편집 결과를 기기에 새 이미지로 저장하고, 저장한 이미지의 `content://` URI 문자열을 반환한다. */
// TODO: 도메인과 저장소 계약에 플랫폼 타입인 Bitmap이 드러나고, 유스케이스는 값을 그대로 넘기기만 한다.
//  스티커 에셋을 :core:resource로 옮긴 뒤 합성을 데이터 레이어로 내리고, 사진 URI와 스티커 목록을 받도록 바꾸는 것을 고려한다.
class SaveEditImageUseCase @Inject constructor(private val repository: EditRepository) {
    suspend operator fun invoke(image: Bitmap): String = repository.saveImage(image = image)
}
