package com.hachiware.scoop.feature.home.impl.contract

/** 홈 화면의 UI 상태. */
internal class HomeUiState {
    override fun equals(other: Any?): Boolean = other is HomeUiState

    override fun hashCode(): Int = javaClass.hashCode()
}
