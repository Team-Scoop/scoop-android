package com.hachiware.scoop.feature.intake.impl.contract

/** Route가 한 번 처리할 작업. */
internal sealed interface IntakeSideEffect {
    data object NavigateToBack : IntakeSideEffect
}
