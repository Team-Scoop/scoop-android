package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import com.hachiware.scoop.domain.template.model.HomeTemplate
import com.hachiware.scoop.domain.template.model.toHomeTemplate
import javax.inject.Inject

/** 홈의 '오늘의 추천 템플릿' 목록을 서버에서 조회한다. */
class GetRecommendedTemplatesUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(size: Int = DefaultSize): List<HomeTemplate> =
        repository.getRecommendedTemplates(size = size)
            .map { model -> model.toHomeTemplate() }

    companion object {
        const val DefaultSize: Int = 5
    }
}
