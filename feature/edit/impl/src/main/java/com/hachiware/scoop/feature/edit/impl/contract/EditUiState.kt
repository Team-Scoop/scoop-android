package com.hachiware.scoop.feature.edit.impl.contract

internal enum class EditMode {
    Editing,
    Sharing,
}

/** 편집 화면에 표시할 상태. */
internal data class EditUiState(
    val imageUri: String = "",
    val title: String = "",
    val mode: EditMode = EditMode.Editing,
)
