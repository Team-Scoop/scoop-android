package com.hachiware.scoop.feature.sticker.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 스티커 탭 메인에서 depth 1 카테고리의 우측 화살표를 눌렀을 때 진입하는 상세 화면 키.
 *
 * @property categoryApiValue 선택한 depth 1 카테고리의 API 식별 문자열 (예: `"TRENDING"`).
 */
@Serializable
data class StickerCategoryDetailKey(
    val categoryApiValue: String,
) : NavKey
