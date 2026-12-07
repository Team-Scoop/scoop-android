package com.hachiware.scoop.data.sample.model

import com.hachiware.scoop.data.sample.datasource.SampleEntity
import com.hachiware.scoop.data.sample.datasource.SampleResponseDto

/** 저장소가 데이터소스의 결과를 공통 형식으로 반환하는 모델. */
data class SampleModel(val id: Long)

internal fun SampleEntity.toSampleModel(): SampleModel = SampleModel(id)
internal fun SampleResponseDto.toSampleModel(): SampleModel = SampleModel(id)
