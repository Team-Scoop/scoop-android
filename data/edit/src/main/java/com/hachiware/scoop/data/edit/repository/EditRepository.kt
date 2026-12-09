package com.hachiware.scoop.data.edit.repository

import com.hachiware.scoop.data.edit.datasource.EditLocalDataSource
import com.hachiware.scoop.data.edit.model.EditModel
import com.hachiware.scoop.data.edit.model.toEditModel

/** 데이터소스의 저장 형식과 관계없이 편집 데이터 한 건을 조회한다. */
interface EditRepository {
    suspend fun getEdit(): EditModel
}

/** 로컬 편집 데이터를 저장소의 공통 모델로 변환한다. */
internal class DefaultEditRepository(
    private val localDataSource: EditLocalDataSource,
) : EditRepository {
    override suspend fun getEdit(): EditModel = localDataSource.getEdit().toEditModel()
}
