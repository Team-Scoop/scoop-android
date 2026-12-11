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

private const val ResourceStickerKeyPrefix = "res:"

/** 진입할 때 받은 리소스 스티커의 키. 리소스 ID는 빌드마다 바뀔 수 있어 앱 밖에 저장하지 않는다. */
internal fun resourceStickerKey(@DrawableRes imageResId: Int): String = "$ResourceStickerKeyPrefix$imageResId"

@DrawableRes
internal fun stickerDrawableRes(stickerKey: String): Int =
    if (stickerKey.startsWith(prefix = ResourceStickerKeyPrefix)) {
        stickerKey.removePrefix(prefix = ResourceStickerKeyPrefix).toInt()
    } else {
        // TODO(resource-owner): 분류별 실제 스티커 에셋이 필요하다. 지금은 패널의 모든 키에 sample_sticker_sparkle을 사용한다.
        R.drawable.sample_sticker_sparkle
    }
