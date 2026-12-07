package com.hachiware.scoop.feature.sample.impl.contract

/** 목적지에서 전달한 ID와 저장소에서 조회한 샘플 ID. */
internal data class SampleUiState(
    val destinationId: String,
    val sampleId: Long? = null,
)
