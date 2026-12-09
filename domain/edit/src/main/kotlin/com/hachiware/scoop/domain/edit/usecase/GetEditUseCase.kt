package com.hachiware.scoop.domain.edit.usecase

import com.hachiware.scoop.data.edit.repository.EditRepository
import com.hachiware.scoop.domain.edit.model.Edit
import com.hachiware.scoop.domain.edit.model.toEdit
import javax.inject.Inject

/** 피처가 저장소를 통해 편집 데이터 한 건을 조회하는 진입점. */
class GetEditUseCase @Inject constructor(private val repository: EditRepository) {
    suspend operator fun invoke(): Edit = repository.getEdit().toEdit()
}
