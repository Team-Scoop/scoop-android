package com.hachiware.scoop.data.sample.repository

import com.hachiware.scoop.data.sample.datasource.SampleLocalDataSource
import com.hachiware.scoop.data.sample.model.toSampleModel
import com.hachiware.scoop.data.sample.model.SampleModel

/** 데이터소스의 저장 형식과 관계없이 샘플 한 건을 조회한다. */
interface SampleRepository {
    suspend fun getSample(): SampleModel
}

/** 로컬 샘플을 저장소의 공통 모델로 변환한다. */
internal class DefaultSampleRepository(
    private val localDataSource: SampleLocalDataSource,
) : SampleRepository {
    override suspend fun getSample(): SampleModel = localDataSource.getSample().toSampleModel()
}
