package com.hachiware.scoop.feature.sticker.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 스티커 템플릿 상세 목록 화면을 여는 Navigation 3 목적지 키.
 *
 * @property keyword 다이얼에서 선택한 템플릿 키워드.
 */
@Serializable
data class StickerTabListKey(val keyword: String) : NavKey
