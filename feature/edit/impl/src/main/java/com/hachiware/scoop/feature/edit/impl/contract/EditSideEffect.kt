package com.hachiware.scoop.feature.edit.impl.contract

/** Route가 한 번 처리할 작업. */
internal sealed interface EditSideEffect {
    data object LoadEdit : EditSideEffect
    data object NavigateBack : EditSideEffect
}
