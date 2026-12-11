package com.hachiware.scoop.feature.sticker.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 스티커 상세 오버레이 화면을 여는 Navigation 3 목적지 키.
 *
 * @property name 스티커 이름.
 * @property imageResId 스티커 이미지 리소스 ID.
 */
@Serializable
data class StickerTabStickerDetailKey(
    val name: String,
    val imageResId: Int,
) : NavKey
