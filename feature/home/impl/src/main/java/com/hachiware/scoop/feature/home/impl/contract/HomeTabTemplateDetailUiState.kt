package com.hachiware.scoop.feature.home.impl.contract

import androidx.compose.runtime.Immutable
import com.hachiware.scoop.domain.template.model.TemplateDetailSticker

/** 홈 탭 템플릿 상세 화면의 UI 상태. */
@Immutable
internal data class HomeTabTemplateDetailUiState(
    val templateId: Long = 0L,
    val templateName: String = "템플릿 이름",
    val previewImageUrl: String? = null,
    val previewImageResId: Int = 0,
    val stickers: List<TemplateDetailSticker> = emptyList(),
    val isBookmarked: Boolean = false,
    val isBookmarkUpdating: Boolean = false,
)
