package com.hachiware.scoop.feature.intake.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 내 스티커 가져오기 화면을 여는 Navigation 3 목적지 키.
 *
 * @property imageUri 진입하자마자 열 사진의 URI. 없으면 화면에서 사진을 고른다.
 */
@Serializable
data class IntakeKey(val imageUri: String? = null) : NavKey
