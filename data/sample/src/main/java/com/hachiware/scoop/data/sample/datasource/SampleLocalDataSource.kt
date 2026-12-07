package com.hachiware.scoop.data.sample.datasource

/**
 * 로컬 저장 형식으로 샘플 한 건을 반환한다.
 * 실제 기능에서는 [DefaultLocalDataSource]와 [SampleEntity]를 :core:datastore 등 실제 구현 모듈에 둔다.
 * 이 샘플에서는 계약과 반환값을 함께 읽을 수 있도록 같은 파일에 예시 구현을 둔다.
 */
interface SampleLocalDataSource {
    suspend fun getSample(): SampleEntity
}

/** 외부 I/O 없이 고정된 ID를 반환하는 샘플 구현체. */
internal class DefaultLocalDataSource : SampleLocalDataSource {
    override suspend fun getSample(): SampleEntity = SampleEntity(id = 1L)
}

/** 로컬 저장 형식으로 표현한 샘플 한 건. */
data class SampleEntity(val id: Long)
