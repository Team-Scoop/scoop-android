package com.hachiware.scoop.data.sample.datasource

/**
 * 원격 응답 형식으로 샘플 한 건을 반환한다.
 * 실제 기능에서는 [DefaultRemoteDataSource]와 [SampleResponseDto]를 :core:network 등 실제 구현 모듈에 둔다.
 * 이 샘플에서는 계약과 반환값을 함께 읽을 수 있도록 같은 파일에 예시 구현을 둔다.
 */
interface SampleRemoteDataSource {
    suspend fun getSample(): SampleResponseDto
}

/** 외부 I/O 없이 고정된 ID를 반환하는 샘플 구현체. */
internal class DefaultRemoteDataSource : SampleRemoteDataSource {
    override suspend fun getSample(): SampleResponseDto = SampleResponseDto(id = 1L)
}

/** 원격 응답 형식으로 표현한 샘플 한 건. */
data class SampleResponseDto(val id: Long)
