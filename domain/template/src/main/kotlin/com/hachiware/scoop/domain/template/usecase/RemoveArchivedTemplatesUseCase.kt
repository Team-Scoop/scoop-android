package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import javax.inject.Inject

/** 보관한 템플릿을 보관함에서 빼는 유스케이스. */
class RemoveArchivedTemplatesUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(ids: Set<Long>) {
        repository.removeArchivedTemplates(ids = ids)
    }
}
