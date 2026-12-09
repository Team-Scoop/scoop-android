package com.hachiware.scoop.domain.edit.model

import com.hachiware.scoop.data.edit.model.EditModel

/** 편집 화면에서 사용하는 도메인 모델. */
data class Edit(val title: String)

internal fun EditModel.toEdit(): Edit = Edit(title = title)
