package com.hachiware.scoop.feature.edit.impl.component

import androidx.annotation.DrawableRes
import com.hachiware.scoop.feature.edit.impl.R
import com.hachiware.scoop.feature.edit.impl.contract.StickerCategory

private val StickerCategory.sampleStickerCount: Int
    get() = when (this) {
        StickerCategory.Minimal -> 7
        StickerCategory.Trend -> 8
        StickerCategory.Travel -> 12
        StickerCategory.Mood -> 5
        StickerCategory.Humor -> 10
    }

internal val StickerCategory.stickerKeys: List<String>
    get() = List(size = sampleStickerCount) { index -> "${name}_$index" }

@DrawableRes
internal fun stickerDrawableRes(@Suppress(names = ["UNUSED_PARAMETER"]) stickerKey: String): Int =
    // TODO(resource-owner): 분류별 실제 스티커 에셋이 필요하다. 지금은 모든 키에 sample_sticker_sparkle을 사용한다.
    R.drawable.sample_sticker_sparkle
