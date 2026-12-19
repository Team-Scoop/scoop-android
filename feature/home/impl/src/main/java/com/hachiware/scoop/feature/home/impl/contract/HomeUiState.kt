package com.hachiware.scoop.feature.home.impl.contract

import com.hachiware.scoop.domain.template.model.MoodDiscoveryCategory
import com.hachiware.scoop.domain.template.model.TemplateMood
import com.hachiware.scoop.domain.template.model.TodayScoopCategory

/** 홈 화면에서 수직으로 전환되는 개별 템플릿 섹션 정보. */
internal data class HomeTemplateSection(
    val title: String,
    val mood: TemplateMood?,
)

internal val DefaultHomeTemplateSections: List<HomeTemplateSection> = buildList {
    add(element = HomeTemplateSection(title = "오늘의 추천 템플릿", mood = null))
    TemplateMood.entries.forEach { mood ->
        add(element = HomeTemplateSection(title = mood.label, mood = mood))
    }
}

/** 홈 화면의 UI 상태. */
internal data class HomeUiState(
    val templateSections: List<HomeTemplateSection> = DefaultHomeTemplateSections,
    val currentSectionIndex: Int = 0,
    val isTemplateSelectorVisible: Boolean = false,
    val pendingSelectedSectionIndex: Int? = null,
    val todayScoopCategories: List<TodayScoopCategory> = emptyList(),
    val moodDiscoveryCategories: List<MoodDiscoveryCategory> = emptyList(),
    val stickerRecommendImages: List<Int> = emptyList(),
) {
    val currentSection: HomeTemplateSection
        get() = templateSections[currentSectionIndex]

    val hasNextSection: Boolean
        get() = currentSectionIndex < templateSections.lastIndex

    val hasPreviousSection: Boolean
        get() = currentSectionIndex > 0
}
