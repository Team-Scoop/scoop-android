package com.hachiware.scoop.data.edit.datasource

/**
 * 원격 응답 형식으로 편집 데이터 한 건을 반환한다.
 * 실제 기능에서는 [DefaultEditRemoteDataSource]와 [EditResponseDto]를 :core:network 등 실제 구현 모듈에 둔다.
 * 지금은 계약과 반환값을 함께 읽을 수 있도록 같은 파일에 임시 구현을 둔다.
 */
interface EditRemoteDataSource {
    suspend fun getEdit(): EditResponseDto
}

/** 외부 I/O 없이 고정된 제목을 반환하는 임시 구현체. */
internal class DefaultEditRemoteDataSource : EditRemoteDataSource {
    override suspend fun getEdit(): EditResponseDto = EditResponseDto(title = "")
}

/** 원격 응답 형식으로 표현한 편집 데이터 한 건. */
data class EditResponseDto(val title: String)
