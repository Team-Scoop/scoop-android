package com.hachiware.scoop.data.edit.model

import com.hachiware.scoop.data.edit.datasource.EditEntity
import com.hachiware.scoop.data.edit.datasource.EditResponseDto

data class EditModel(val title: String)

internal fun EditEntity.toEditModel(): EditModel = EditModel(title = title)
internal fun EditResponseDto.toEditModel(): EditModel = EditModel(title = title)
