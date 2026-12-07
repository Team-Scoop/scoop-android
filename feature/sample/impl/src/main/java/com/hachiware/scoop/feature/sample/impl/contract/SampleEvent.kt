package com.hachiware.scoop.feature.sample.impl.contract

/** 화면 진입 시의 조회 요청과 유스케이스의 조회 결과. */
internal sealed interface SampleEvent {
    data object RequestSample : SampleEvent
    data class SampleLoaded(val id: Long) : SampleEvent
}
