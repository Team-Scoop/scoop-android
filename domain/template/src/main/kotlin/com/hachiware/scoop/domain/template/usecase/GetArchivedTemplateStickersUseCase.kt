package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import com.hachiware.scoop.domain.template.model.ArchivedTemplateSticker
import com.hachiware.scoop.domain.template.model.toArchivedTemplateSticker
import javax.inject.Inject

/** 보관한 템플릿에 적용된 스티커 목록을 조회하는 유스케이스. */
class GetArchivedTemplateStickersUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(templateId: Long): List<ArchivedTemplateSticker> =
        repository.getArchivedTemplateStickers(templateId = templateId)
            .map { model -> model.toArchivedTemplateSticker() }
}
