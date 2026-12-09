package com.hachiware.scoop.data.edit.datasource

/**
 * 로컬 저장 형식으로 편집 데이터 한 건을 반환한다.
 * 실제 기능에서는 [DefaultEditLocalDataSource]와 [EditEntity]를 :core:datastore 등 실제 구현 모듈에 둔다.
 * 지금은 계약과 반환값을 함께 읽을 수 있도록 같은 파일에 임시 구현을 둔다.
 */
interface EditLocalDataSource {
    suspend fun getEdit(): EditEntity
}

/** 외부 I/O 없이 고정된 제목을 반환하는 임시 구현체. */
internal class DefaultEditLocalDataSource : EditLocalDataSource {
    override suspend fun getEdit(): EditEntity = EditEntity(title = "")
}

/** 로컬 저장 형식으로 표현한 편집 데이터 한 건. */
data class EditEntity(val title: String)
