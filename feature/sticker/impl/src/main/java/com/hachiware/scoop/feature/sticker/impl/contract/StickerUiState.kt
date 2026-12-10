package com.hachiware.scoop.feature.sticker.impl.contract

/** 스티커 화면의 UI 상태. */
internal data class StickerUiState(
    val categories: List<String> = DefaultStickerCategories,
    val selectedCategoryIndex: Int = 3, // 초기 강조 항목: 미니멀
)

private val DefaultStickerCategories: List<String> = listOf(
    "일상",
    "여행",
    "날씨",
    "미니멀",
    "트렌드",
    "유머",
    "키치",
    "러블리",
    "빈티지",
)
