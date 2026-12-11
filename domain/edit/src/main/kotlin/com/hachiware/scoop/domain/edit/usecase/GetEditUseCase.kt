package com.hachiware.scoop.domain.edit.usecase

import com.hachiware.scoop.data.edit.repository.EditRepository
import com.hachiware.scoop.domain.edit.model.Edit
import com.hachiware.scoop.domain.edit.model.toEdit
import javax.inject.Inject

class GetEditUseCase @Inject constructor(private val repository: EditRepository) {
    suspend operator fun invoke(): Edit = repository.getEdit().toEdit()
}
