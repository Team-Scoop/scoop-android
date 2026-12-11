package com.hachiware.scoop.data.template.datasource

import com.hachiware.scoop.core.resource.R as ResourceR

/** 서버 연동 전까지 번들 리소스에서 추천 스티커 이미지 리소스 2개를 제공하는 로컬 데이터소스. */
internal interface StickerRecommendLocalDataSource {
    suspend fun getStickerRecommendImages(): List<Int>
}

internal class DefaultStickerRecommendLocalDataSource : StickerRecommendLocalDataSource {
    // TODO(resource-owner): 스티커 추천 전용 이미지 리소스 2개 추가 시 아래 목록을 교체한다.
    private val recommendImages: List<Int> = listOf(
        ResourceR.drawable.sticker_grid_top_1,
        ResourceR.drawable.sticker_grid_bottom,
        ResourceR.drawable.banner_graphic,
    )

    override suspend fun getStickerRecommendImages(): List<Int> = recommendImages
}
