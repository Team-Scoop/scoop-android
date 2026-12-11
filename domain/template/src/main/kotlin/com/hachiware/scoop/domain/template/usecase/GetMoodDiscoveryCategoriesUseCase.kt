package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import com.hachiware.scoop.domain.template.model.MoodDiscoveryCategory
import com.hachiware.scoop.domain.template.model.toMoodDiscoveryCategory
import javax.inject.Inject

/** 무드 탐색 카테고리 목록을 조회하는 유스케이스. */
class GetMoodDiscoveryCategoriesUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(): List<MoodDiscoveryCategory> =
        repository.getMoodDiscoveryCategories().map { category -> category.toMoodDiscoveryCategory() }
}
