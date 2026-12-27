package com.hachiware.scoop.feature.sticker.impl.contract

import com.hachiware.scoop.domain.sticker.model.StickerItem
import com.hachiware.scoop.domain.sticker.model.StickerSubCategory

/** 스티커 카테고리 상세 화면에서 발생하는 사용자·데이터 이벤트. */
internal sealed interface StickerCategoryDetailEvent {
    data class StickersLoaded(
        val stickers: List<StickerItem>,
    ) : StickerCategoryDetailEvent

    data object StickersLoadFailed : StickerCategoryDetailEvent

    data class SubCategorySelected(
        val subCategory: StickerSubCategory,
    ) : StickerCategoryDetailEvent
}
