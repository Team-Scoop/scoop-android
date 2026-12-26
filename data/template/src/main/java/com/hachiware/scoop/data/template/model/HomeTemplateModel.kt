package com.hachiware.scoop.data.template.model

import com.hachiware.scoop.data.template.remote.MoodTemplatesResponse
import com.hachiware.scoop.data.template.remote.TemplateResponse

/** 서버에서 조회한 개별 홈 템플릿 모델이다. */
data class HomeTemplateModel(
    val id: Long,
    val name: String,
    val templateMood: String,
    val templateUrl: String,
)

/** 서버에서 조회한 무드별 템플릿 묶음 모델이다. */
data class MoodTemplatesGroupModel(
    val templateMood: String,
    val templates: List<HomeTemplateModel>,
)

internal fun TemplateResponse.toHomeTemplateModel(): HomeTemplateModel = HomeTemplateModel(
    id = id,
    name = name,
    templateMood = templateMood,
    templateUrl = templateUrl,
)

internal fun MoodTemplatesResponse.toMoodTemplatesGroupModel(): MoodTemplatesGroupModel =
    MoodTemplatesGroupModel(
        templateMood = templateMood,
        templates = templates.map { template -> template.toHomeTemplateModel() },
    )
