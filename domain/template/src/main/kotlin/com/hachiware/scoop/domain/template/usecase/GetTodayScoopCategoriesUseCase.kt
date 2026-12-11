package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import com.hachiware.scoop.domain.template.model.TodayScoopCategory
import com.hachiware.scoop.domain.template.model.toTodayScoopCategory
import javax.inject.Inject

/** 오늘의 한 스쿱 카테고리 목록을 조회하는 유스케이스. */
class GetTodayScoopCategoriesUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(): List<TodayScoopCategory> =
        repository.getTodayScoopCategories().map { category -> category.toTodayScoopCategory() }
}
