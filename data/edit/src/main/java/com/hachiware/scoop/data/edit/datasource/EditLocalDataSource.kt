package com.hachiware.scoop.data.edit.datasource

/**
 * 실제 기능에서는 [DefaultEditLocalDataSource]와 [EditEntity]를 :core:datastore 등 실제 구현 모듈에 둔다.
 * 지금은 계약과 반환값을 함께 읽을 수 있도록 같은 파일에 임시 구현을 둔다.
 */
interface EditLocalDataSource {
    suspend fun getEdit(): EditEntity
}

internal class DefaultEditLocalDataSource : EditLocalDataSource {
    override suspend fun getEdit(): EditEntity = EditEntity(title = "")
}

data class EditEntity(val title: String)
