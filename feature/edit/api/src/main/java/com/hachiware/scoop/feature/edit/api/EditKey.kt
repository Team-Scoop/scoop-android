package com.hachiware.scoop.feature.edit.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 편집 화면을 여는 Navigation 3 목적지 키. 본 앱과 데모 앱이 같은 타입으로 화면에 진입한다.
 * 호스트는 이 키를 백 스택에 넣고, 화면 등록 함수는 복원된 키로 같은 목적지를 연다.
 */
@Serializable
data object EditKey : NavKey
