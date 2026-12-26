package com.hachiware.scoop.domain.template.model

import com.hachiware.scoop.data.template.model.HomeTemplateModel
import com.hachiware.scoop.data.template.model.MoodTemplatesGroupModel

/**
 * 홈 화면에서 표출하는 개별 템플릿 도메인 모델.
 * 서버 응답의 모든 필드를 보존해 UI 계층과 후속 화면에서 재사용할 수 있다.
 */
data class HomeTemplate(
    val id: Long,
    val name: String,
    val templateMood: TemplateMood?,
    val rawTemplateMood: String,
    val templateUrl: String,
)

/** 무드별로 묶인 홈 템플릿 목록 도메인 모델. */
data class MoodTemplatesGroup(
    val templateMood: TemplateMood?,
    val rawTemplateMood: String,
    val templates: List<HomeTemplate>,
)

internal fun HomeTemplateModel.toHomeTemplate(): HomeTemplate = HomeTemplate(
    id = id,
    name = name,
    templateMood = TemplateMood.fromApiValue(apiValue = templateMood),
    rawTemplateMood = templateMood,
    templateUrl = templateUrl,
)

internal fun MoodTemplatesGroupModel.toMoodTemplatesGroup(): MoodTemplatesGroup =
    MoodTemplatesGroup(
        templateMood = TemplateMood.fromApiValue(apiValue = templateMood),
        rawTemplateMood = templateMood,
        templates = templates.map { template -> template.toHomeTemplate() },
    )
