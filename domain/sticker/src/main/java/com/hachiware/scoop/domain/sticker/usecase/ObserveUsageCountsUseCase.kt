package com.hachiware.scoop.domain.sticker.usecase

import com.hachiware.scoop.data.sticker.repository.UsageRepository
import com.hachiware.scoop.domain.sticker.model.UsageCounts
import com.hachiware.scoop.domain.sticker.model.toUsageCounts
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveUsageCountsUseCase @Inject constructor(private val repository: UsageRepository) {
    operator fun invoke(): Flow<UsageCounts> = repository.usageCounts
        .map { model -> model.toUsageCounts() }
}
