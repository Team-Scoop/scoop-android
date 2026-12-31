package com.hachiware.scoop.domain.sticker.usecase

import android.util.Log
import com.hachiware.scoop.data.sticker.repository.UsageRepository
import com.hachiware.scoop.domain.sticker.model.Usage
import java.io.IOException
import javax.inject.Inject

/** 스티커나 템플릿을 한 번 사용했다고 기록하는 유스케이스. 저장하지 못해도 사용자의 동작을 막지 않는다. */
class RecordUsageUseCase @Inject constructor(private val repository: UsageRepository) {
    suspend operator fun invoke(usage: Usage) {
        try {
            when (usage) {
                is Usage.CatalogSticker -> repository.recordUsage(catalogStickerIds = setOf(element = usage.stickerId))
                is Usage.MySticker -> repository.recordUsage(myStickerIds = setOf(element = usage.stickerId))
                is Usage.Template -> repository.recordUsage(
                    catalogStickerIds = usage.stickerIds,
                    templateIds = setOf(element = usage.templateId),
                )
            }
        } catch (exception: IOException) {
            Log.w("RecordUsageUseCase", "사용 횟수를 저장하지 못했다.", exception)
        }
    }
}
