package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import com.hachiware.scoop.domain.template.model.TemplateDetailSticker
import com.hachiware.scoop.domain.template.model.toTemplateDetailSticker
import javax.inject.Inject

/** 선택한 템플릿 ID에 포함된 스티커 목록을 서버에서 조회한다. */
class GetTemplateDetailStickersUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(templateId: Long): List<TemplateDetailSticker> =
        repository.getTemplateDetailStickers(templateId = templateId)
            .map { model -> model.toTemplateDetailSticker() }
}
