package com.hachiware.scoop.data.edit.model

import com.hachiware.scoop.data.edit.datasource.EditEntity
import com.hachiware.scoop.data.edit.datasource.EditResponseDto

/** 저장소가 데이터소스의 결과를 공통 형식으로 반환하는 모델. */
data class EditModel(val title: String)

internal fun EditEntity.toEditModel(): EditModel = EditModel(title = title)
internal fun EditResponseDto.toEditModel(): EditModel = EditModel(title = title)
