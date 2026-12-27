package com.hachiware.scoop.feature.sticker.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 스티커 상세 오버레이 화면을 여는 Navigation 3 목적지 키.
 *
 * @property stickerId 서버 보관함 조회·저장·삭제에 사용하는 스티커 ID.
 * @property name 스티커 이름.
 * @property imageResId 로컬 스티커 이미지 리소스 ID.
 * @property imageUrl 서버에서 전달받은 스티커 이미지 URL.
 */
@Serializable
data class StickerTabStickerDetailKey(
    val stickerId: Long = 0L,
    val name: String,
    val imageResId: Int = 0,
    val imageUrl: String? = null,
) : NavKey
