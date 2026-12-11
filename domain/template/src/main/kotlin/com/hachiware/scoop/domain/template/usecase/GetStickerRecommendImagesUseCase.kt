package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import javax.inject.Inject

/** 홈 추천 스티커 이미지 리소스 목록을 조회하는 유스케이스. */
class GetStickerRecommendImagesUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(): List<Int> =
        repository.getStickerRecommendImages()
}
