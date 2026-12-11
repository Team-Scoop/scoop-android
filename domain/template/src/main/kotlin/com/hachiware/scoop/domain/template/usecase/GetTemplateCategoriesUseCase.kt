package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import com.hachiware.scoop.domain.template.model.TemplateCategory
import com.hachiware.scoop.domain.template.model.toTemplateCategory
import javax.inject.Inject

/** 모든 피처에서 템플릿 키워드별 이미지 목록을 조회하는 유스케이스. */
class GetTemplateCategoriesUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(): List<TemplateCategory> =
        repository.getTemplateCategories().map { model -> model.toTemplateCategory() }
}
