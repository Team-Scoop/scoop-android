package com.hachiware.scoop.domain.sticker.model

import com.hachiware.scoop.data.sticker.model.UsageCountsModel

/** 이 기기에서 스티커와 템플릿을 사용한 횟수. 사용한 적이 없는 ID는 담지 않는다. */
data class UsageCounts(
    val catalogStickers: Map<Long, Int> = emptyMap(),
    val myStickers: Map<String, Int> = emptyMap(),
    val templates: Map<Long, Int> = emptyMap(),
)

internal fun UsageCountsModel.toUsageCounts(): UsageCounts = UsageCounts(
    catalogStickers = catalogStickers,
    myStickers = myStickers,
    templates = templates,
)
