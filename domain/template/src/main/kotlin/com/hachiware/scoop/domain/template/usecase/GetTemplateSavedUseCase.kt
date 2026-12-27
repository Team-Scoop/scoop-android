package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import javax.inject.Inject

/** 특정 템플릿이 사용자 보관함에 저장되어 있는지 조회한다. */
class GetTemplateSavedUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(templateId: Long): Boolean =
        repository.isTemplateSaved(templateId = templateId)
}
