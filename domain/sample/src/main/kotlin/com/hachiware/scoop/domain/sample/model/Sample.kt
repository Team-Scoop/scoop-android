package com.hachiware.scoop.domain.sample.model

import com.hachiware.scoop.data.sample.model.SampleModel

/** 샘플 화면에서 사용하는 도메인 모델. */
data class Sample(val id: Long)


internal fun SampleModel.toSample(): Sample = Sample(id)