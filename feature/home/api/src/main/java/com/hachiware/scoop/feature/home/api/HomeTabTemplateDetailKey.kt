package com.hachiware.scoop.feature.home.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 홈 탭 템플릿 상세 오버레이 화면을 여는 Navigation 3 목적지 키.
 *
 * @property templateId 서버 템플릿 상세 스티커 조회에 사용하는 템플릿 ID.
 * @property keyword 선택한 템플릿 조회용 키워드.
 * @property templateName 상세 상단에 표시할 템플릿 이름.
 * @property previewImageUrl 메인 프리뷰에 표시할 서버 이미지 URL.
 * @property previewImageResId 로컬 폴백 프리뷰 이미지 리소스 ID.
 */
@Serializable
data class HomeTabTemplateDetailKey(
    val templateId: Long = 0L,
    val keyword: String,
    val templateName: String = "템플릿 이름",
    val previewImageUrl: String? = null,
    val previewImageResId: Int = 0,
) : NavKey
