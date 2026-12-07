package com.hachiware.scoop.feature.sample.impl.contract

/** Route가 한 번 처리할 작업. */
internal sealed interface SampleSideEffect {
    data object LoadSample : SampleSideEffect
}
