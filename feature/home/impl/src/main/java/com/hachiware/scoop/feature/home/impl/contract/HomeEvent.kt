package com.hachiware.scoop.feature.home.impl.contract

import com.hachiware.scoop.domain.template.model.MoodDiscoveryCategory
import com.hachiware.scoop.domain.template.model.TodayScoopCategory

/** 홈 화면에서 발생하는 사용자 및 데이터 이벤트. */
internal sealed interface HomeEvent {
    data class TodayScoopCategoriesLoaded(val categories: List<TodayScoopCategory>) : HomeEvent
    data class MoodDiscoveryCategoriesLoaded(val categories: List<MoodDiscoveryCategory>) : HomeEvent
    data class StickerRecommendImagesLoaded(val images: List<Int>) : HomeEvent
}
