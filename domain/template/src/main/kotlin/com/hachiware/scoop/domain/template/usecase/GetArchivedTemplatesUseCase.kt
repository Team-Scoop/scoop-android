package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import com.hachiware.scoop.domain.template.model.ArchivedTemplate
import com.hachiware.scoop.domain.template.model.toArchivedTemplate
import javax.inject.Inject

/** 보관한 템플릿을 보관한 시각 순서로 조회하는 유스케이스. */
class GetArchivedTemplatesUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(oldestFirst: Boolean): List<ArchivedTemplate> =
        repository.getArchivedTemplates(oldestFirst = oldestFirst).map { model -> model.toArchivedTemplate() }
}
