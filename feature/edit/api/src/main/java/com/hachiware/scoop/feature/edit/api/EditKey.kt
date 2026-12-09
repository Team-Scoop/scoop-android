package com.hachiware.scoop.feature.edit.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 편집 화면을 여는 Navigation 3 목적지 키. 본 앱과 데모 앱이 같은 타입으로 화면에 진입한다.
 * 호스트는 이 키를 백 스택에 넣고, 화면 등록 함수는 복원된 키로 같은 목적지를 연다.
 *
 * 키는 백 스택에 직렬화되어 저장되므로 식별자와 가벼운 값만 담는다.
 * 템플릿의 사전 정의 스티커처럼 큰 데이터는 ID만 받아 ViewModel이 조회한다.
 *
 * TODO: Photo Picker URI는 접근 권한이 임시라 프로세스 복원 뒤에 읽지 못할 수 있다.
 *  저장·공유 단계에서 앱 캐시로 복사한 경로를 전달하는 방식으로 바꾼다.
 *
 * @property imageUri 편집할 사진의 `content://` URI 문자열.
 */
@Serializable
data class EditKey(
    val imageUri: String,
) : NavKey
