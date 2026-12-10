package com.hachiware.scoop.feature.sticker.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 스티커 탭 화면을 여는 Navigation 3 목적지 키. 본 앱과 데모 앱이 같은 타입으로 화면에 진입한다.
 */
@Serializable
data object StickerKey : NavKey
