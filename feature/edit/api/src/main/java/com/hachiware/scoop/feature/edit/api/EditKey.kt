package com.hachiware.scoop.feature.edit.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 키는 백 스택에 직렬화되어 저장되므로 식별자와 가벼운 값만 담는다.
 * 템플릿의 사전 정의 스티커처럼 큰 데이터는 ID만 받아 ViewModel이 조회한다.
 *
 * TODO: Photo Picker URI는 접근 권한이 임시라 프로세스 복원 뒤에 읽지 못할 수 있다.
 *  저장·공유 단계에서 앱 캐시로 복사한 경로를 전달하는 방식으로 바꾼다.
 */
@Serializable
data class EditKey(
    val imageUri: String,
) : NavKey
