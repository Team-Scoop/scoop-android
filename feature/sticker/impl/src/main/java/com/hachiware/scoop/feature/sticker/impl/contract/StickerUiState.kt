package com.hachiware.scoop.feature.sticker.impl.contract

import androidx.compose.runtime.Immutable
import com.hachiware.scoop.domain.sticker.model.StickerCategory
import com.hachiware.scoop.domain.sticker.model.StickerItem
import com.hachiware.scoop.domain.sticker.model.StickerSubCategory
import com.hachiware.scoop.domain.template.model.TemplateCategory

/**
 * 스티커 탭 메인 및 상세 화면에서 사용하는 개별 스티커 UI 모델.
 * 서버 응답의 모든 필드를 보존해 UI 표출 및 후속 화면에서 재사용한다.
 */
@Immutable
internal data class StickerPreviewUiItem(
    val id: String,
    val stickerId: Long = 0L,
    val name: String,
    val firstStickerMood: StickerCategory? = null,
    val rawFirstStickerMood: String = "",
    val secondStickerMood: StickerSubCategory? = null,
    val rawSecondStickerMood: String = "",
    val imageResId: Int = 0,
    val imageUrl: String? = null,
)

internal fun StickerItem.toPreviewUiItem(): StickerPreviewUiItem = StickerPreviewUiItem(
    id = id.toString(),
    stickerId = id,
    name = name,
    firstStickerMood = firstStickerMood,
    rawFirstStickerMood = rawFirstStickerMood,
    secondStickerMood = secondStickerMood,
    rawSecondStickerMood = rawSecondStickerMood,
    imageUrl = stickerUrl,
)

/** 스티커 탭의 depth 1 카테고리 섹션 UI 모델. */
@Immutable
internal data class StickerCategorySectionUiModel(
    val category: StickerCategory,
    val stickers: List<StickerPreviewUiItem>,
)

/** 스티커 화면의 UI 상태. */
@Immutable
internal data class StickerUiState(
    val categorySections: List<StickerCategorySectionUiModel> = emptyList(),
    val isRefreshing: Boolean = false,
    val categories: List<TemplateCategory> = emptyList(),
    val selectedCategoryIndex: Int = 3, // 기존 버전(StickerPreviousVerScreen) 호환용
)
