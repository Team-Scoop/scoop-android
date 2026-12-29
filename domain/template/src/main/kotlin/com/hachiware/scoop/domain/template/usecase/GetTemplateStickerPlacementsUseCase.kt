package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import com.hachiware.scoop.domain.template.model.TemplateStickerPlacement
import com.hachiware.scoop.domain.template.model.toTemplateStickerPlacement
import javax.inject.Inject

/** 템플릿에 놓인 스티커의 위치, 크기, 회전을 조회하는 유스케이스. */
class GetTemplateStickerPlacementsUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(templateId: Long): List<TemplateStickerPlacement> =
        repository.getTemplateStickerPlacements(templateId = templateId)
            .map { model -> model.toTemplateStickerPlacement() }
}
