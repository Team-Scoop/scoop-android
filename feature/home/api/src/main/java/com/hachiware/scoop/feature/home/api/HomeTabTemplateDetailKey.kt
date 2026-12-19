package com.hachiware.scoop.feature.home.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 홈 탭 템플릿 상세 오버레이 화면을 여는 Navigation 3 목적지 키.
 *
 * @property keyword 선택한 템플릿 조회용 키워드.
 * @property previewImageResId 메인 프리뷰에 표시할 대표 이미지 리소스 ID.
 */
@Serializable
data class HomeTabTemplateDetailKey(
    val keyword: String,
    val previewImageResId: Int,
) : NavKey
