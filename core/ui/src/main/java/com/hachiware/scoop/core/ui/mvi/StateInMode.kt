package com.hachiware.scoop.core.ui.mvi

/** [BaseViewModel.uiState]의 구독 여부에 따른 이벤트 수집 방식. */
enum class StateInMode {
    /** 구독자가 있는 동안 이벤트를 수집한다. 수집을 재개하면 마지막 화면 상태에서 이어 간다. */
    WHILE_SUBSCRIBED,

    /** 첫 구독부터 ViewModel이 종료될 때까지 구독자 수와 관계없이 이벤트를 수집한다. */
    LAZILY,
}
