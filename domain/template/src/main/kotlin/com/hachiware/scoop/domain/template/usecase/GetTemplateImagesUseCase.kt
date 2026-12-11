package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import com.hachiware.scoop.domain.template.model.TemplateSticker
import com.hachiware.scoop.domain.template.model.toTemplateSticker
import javax.inject.Inject

/** 특정 템플릿 키워드에 해당하는 스티커 목록을 조회하는 유스케이스. */
class GetTemplateImagesUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(keyword: String): List<TemplateSticker> =
        repository.getTemplateStickers(keyword = keyword).map { sticker -> sticker.toTemplateSticker() }
}
