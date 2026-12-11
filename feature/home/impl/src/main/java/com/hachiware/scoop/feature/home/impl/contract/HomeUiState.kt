package com.hachiware.scoop.feature.home.impl.contract

import com.hachiware.scoop.domain.template.model.MoodDiscoveryCategory
import com.hachiware.scoop.domain.template.model.TodayScoopCategory

/** 홈 화면의 UI 상태. */
internal data class HomeUiState(
    val todayScoopCategories: List<TodayScoopCategory> = emptyList(),
    val moodDiscoveryCategories: List<MoodDiscoveryCategory> = emptyList(),
    val stickerRecommendImages: List<Int> = emptyList(),
)
