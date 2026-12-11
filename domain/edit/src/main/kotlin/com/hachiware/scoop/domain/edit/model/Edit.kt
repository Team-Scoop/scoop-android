package com.hachiware.scoop.domain.edit.model

import com.hachiware.scoop.data.edit.model.EditModel

data class Edit(val title: String)

internal fun EditModel.toEdit(): Edit = Edit(title = title)
