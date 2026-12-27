package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import javax.inject.Inject

/** 템플릿을 사용자 보관함에 저장한다. */
class SaveArchivedTemplateUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(templateId: Long) {
        repository.saveArchivedTemplate(templateId = templateId)
    }
}
