package com.hachiware.scoop.feature.edit.impl.component

import androidx.annotation.DrawableRes
import com.hachiware.scoop.feature.edit.impl.R
import com.hachiware.scoop.feature.edit.impl.contract.StickerCategory

/** 분류마다 보여주는 샘플 스티커 수다. */
private val StickerCategory.sampleStickerCount: Int
    get() = when (this) {
        StickerCategory.Minimal -> 7
        StickerCategory.Trend -> 8
        StickerCategory.Travel -> 12
        StickerCategory.Mood -> 5
        StickerCategory.Humor -> 10
    }

/** 분류에 속한 스티커 키 목록이다. 키는 편집 문서에 저장되어 캔버스에서 같은 스티커를 다시 그리는 데 쓴다. */
internal val StickerCategory.stickerKeys: List<String>
    get() = List(size = sampleStickerCount) { index -> "${name}_$index" }

/** 스티커 키에 해당하는 이미지다. */
@DrawableRes
internal fun stickerDrawableRes(@Suppress(names = ["UNUSED_PARAMETER"]) stickerKey: String): Int =
    // TODO(resource-owner): 분류별 실제 스티커 에셋이 필요하다. 지금은 모든 키에 sample_sticker_sparkle을 사용한다.
    R.drawable.sample_sticker_sparkle
