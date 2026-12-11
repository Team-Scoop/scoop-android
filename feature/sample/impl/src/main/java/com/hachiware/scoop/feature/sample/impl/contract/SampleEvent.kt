package com.hachiware.scoop.feature.sample.impl.contract

/** 샘플 조회와 화면 입력을 리듀서에 전달하는 이벤트. */
internal sealed interface SampleEvent {
    data object BackClicked : SampleEvent
    data object DestinationIdClicked : SampleEvent
    data object RequestSample : SampleEvent
    data class SampleLoaded(val id: Long) : SampleEvent
}
