package com.hachiware.scoop.domain.archive.usecase

import com.hachiware.scoop.data.archive.repository.ArchiveSortRepository
import com.hachiware.scoop.domain.archive.model.ArchiveSortOrders
import com.hachiware.scoop.domain.archive.model.toArchiveSortOrders
import javax.inject.Inject

/** 보관함의 탭별 정렬 기준을 조회하는 유스케이스. */
class GetArchiveSortOrdersUseCase @Inject constructor(private val repository: ArchiveSortRepository) {
    suspend operator fun invoke(): ArchiveSortOrders = repository.getSortOrders().toArchiveSortOrders()
}
