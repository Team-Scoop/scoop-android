package com.hachiware.scoop.domain.archive.usecase

import com.hachiware.scoop.data.archive.repository.ArchiveSortRepository
import com.hachiware.scoop.domain.archive.model.ArchiveSortOrder
import javax.inject.Inject

/** 보관함 템플릿 탭의 정렬 기준을 저장하는 유스케이스. */
class SaveTemplateSortOrderUseCase @Inject constructor(private val repository: ArchiveSortRepository) {
    suspend operator fun invoke(sortOrder: ArchiveSortOrder) =
        repository.saveTemplateSortOrder(sortOrder = sortOrder.storedValue)
}
