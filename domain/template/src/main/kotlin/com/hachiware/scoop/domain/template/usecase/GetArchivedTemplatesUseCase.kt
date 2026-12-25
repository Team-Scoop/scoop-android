package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import com.hachiware.scoop.domain.template.model.ArchivedTemplate
import com.hachiware.scoop.domain.template.model.toArchivedTemplate
import javax.inject.Inject

/** 보관한 템플릿 목록을 조회하는 유스케이스. */
class GetArchivedTemplatesUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(): List<ArchivedTemplate> =
        repository.getArchivedTemplates().map { model -> model.toArchivedTemplate() }
}
