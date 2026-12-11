package com.hachiware.scoop.feature.sticker.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 템플릿 상세 오버레이 화면을 여는 Navigation 3 목적지 키.
 *
 * @property keyword 선택한 템플릿 키워드.
 */
@Serializable
data class StickerTabTemplateDetailKey(
    val keyword: String,
) : NavKey
