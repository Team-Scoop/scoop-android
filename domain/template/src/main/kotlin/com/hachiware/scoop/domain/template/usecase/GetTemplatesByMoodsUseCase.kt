package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import com.hachiware.scoop.domain.template.model.MoodTemplatesGroup
import com.hachiware.scoop.domain.template.model.TemplateMood
import com.hachiware.scoop.domain.template.model.toMoodTemplatesGroup
import javax.inject.Inject

/** 홈의 무드별 템플릿 목록을 서버에서 일괄 조회한다. */
class GetTemplatesByMoodsUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(
        moods: List<TemplateMood> = TemplateMood.entries,
    ): List<MoodTemplatesGroup> =
        repository.getTemplatesByMoods(
            moodApiValues = moods.map { mood -> mood.apiValue },
        ).map { group -> group.toMoodTemplatesGroup() }
}
