package com.hachiware.scoop.data.edit.datasource

/**
 * 실제 기능에서는 [DefaultEditRemoteDataSource]와 [EditResponseDto]를 :core:network 등 실제 구현 모듈에 둔다.
 * 지금은 계약과 반환값을 함께 읽을 수 있도록 같은 파일에 임시 구현을 둔다.
 */
interface EditRemoteDataSource {
    suspend fun getEdit(): EditResponseDto
}

internal class DefaultEditRemoteDataSource : EditRemoteDataSource {
    override suspend fun getEdit(): EditResponseDto = EditResponseDto(title = "")
}

data class EditResponseDto(val title: String)
