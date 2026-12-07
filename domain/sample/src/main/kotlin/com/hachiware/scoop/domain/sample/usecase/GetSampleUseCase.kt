package com.hachiware.scoop.domain.sample.usecase

import com.hachiware.scoop.data.sample.repository.SampleRepository
import com.hachiware.scoop.domain.sample.model.Sample
import com.hachiware.scoop.domain.sample.model.toSample
import javax.inject.Inject

/** 피처가 저장소를 통해 샘플 한 건을 조회하는 진입점. */
class GetSampleUseCase @Inject constructor(private val repository: SampleRepository) {
    suspend operator fun invoke(): Sample = repository.getSample().toSample()
}
