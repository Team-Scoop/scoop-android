package com.hachiware.scoop.feature.home.impl.contract

import androidx.compose.runtime.Immutable
import com.hachiware.scoop.domain.template.model.HomeTemplate
import com.hachiware.scoop.domain.template.model.MoodDiscoveryCategory
import com.hachiware.scoop.domain.template.model.TemplateMood
import com.hachiware.scoop.domain.template.model.TodayScoopCategory

/**
 * 홈 화면 UI 계층에서 사용하는 개별 템플릿 모델.
 * 서버 응답의 모든 필드를 보존해 배너 표출 및 후속 기능에서 재사용한다.
 */
@Immutable
internal data class HomeTemplateUiItem(
    val id: Long,
    val name: String,
    val templateMood: TemplateMood?,
    val rawTemplateMood: String,
    val templateUrl: String,
)

internal fun HomeTemplate.toUiItem(): HomeTemplateUiItem = HomeTemplateUiItem(
    id = id,
    name = name,
    templateMood = templateMood,
    rawTemplateMood = rawTemplateMood,
    templateUrl = templateUrl,
)

/** 홈 화면에서 수직으로 전환되는 개별 템플릿 섹션 정보. */
@Immutable
internal data class HomeTemplateSection(
    val title: String,
    val mood: TemplateMood?,
    val templates: List<HomeTemplateUiItem> = emptyList(),
)

internal val DefaultHomeTemplateSections: List<HomeTemplateSection> = buildList {
    add(element = HomeTemplateSection(title = "오늘의 추천 템플릿", mood = null))
    TemplateMood.entries.forEach { mood ->
        add(element = HomeTemplateSection(title = mood.label, mood = mood))
    }
}

/** 홈 화면의 UI 상태. */
@Immutable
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
