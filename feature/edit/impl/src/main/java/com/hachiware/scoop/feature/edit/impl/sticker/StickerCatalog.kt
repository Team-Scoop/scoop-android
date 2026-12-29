package com.hachiware.scoop.feature.edit.impl.sticker

import androidx.annotation.DrawableRes
import com.hachiware.scoop.feature.edit.impl.contract.StickerCategory
import com.hachiware.scoop.core.resource.R as ResourceR

private val StickerCategory.imageResIds: List<Int>
    get() = when (this) {
        // 서버 이미지나 사용자가 저장한 파일이라 앱에 담긴 리소스가 없다.
        StickerCategory.Saved, StickerCategory.MyStickers -> emptyList()

        StickerCategory.YearEnd -> listOf(
            ResourceR.drawable.holiday_santa_kitten_gift,
            ResourceR.drawable.holiday_cat_ornament,
            ResourceR.drawable.holiday_sylvanian_duo,
        )

        StickerCategory.Travel -> listOf(
            ResourceR.drawable.trip_paid_myself,
            ResourceR.drawable.trip_restaurant_review,
            ResourceR.drawable.trip_photo_memories,
        )

        StickerCategory.Animal -> listOf(
            ResourceR.drawable.animal_chihuahua,
            ResourceR.drawable.animal_sleepy_puppy,
            ResourceR.drawable.animal_fluffy_white_dog,
        )

        StickerCategory.Humor -> listOf(
            ResourceR.drawable.humor_la_eul_la_bubble,
            ResourceR.drawable.humor_skull_x100,
            ResourceR.drawable.humor_good_vibes,
        )

        StickerCategory.Pixel -> listOf(
            ResourceR.drawable.pixel_dino,
            ResourceR.drawable.pixel_black_cat,
            ResourceR.drawable.pixel_white_cat,
        )

        // TODO(resource-owner): 시안의 첫 번째 스티커는 "2027"인데 리소스가 없어 임시로 minimal_1(사과)을 쓴다.
        StickerCategory.Minimal -> listOf(
            ResourceR.drawable.minimal_1,
            ResourceR.drawable.minimal_2,
            ResourceR.drawable.minimal_3,
        )

        StickerCategory.Kitsch -> listOf(
            ResourceR.drawable.kitsch_chrome_heart,
            ResourceR.drawable.kitsch_chrome_cherries,
            ResourceR.drawable.kitsch_chrome_clip,
        )
    }

internal val StickerCategory.stickerKeys: List<String>
    get() = imageResIds.map { imageResId -> resourceStickerKey(imageResId = imageResId) }

private const val ResourceStickerKeyPrefix = "res:"

/** 스티커 리소스의 키. 리소스 ID는 빌드마다 바뀔 수 있어 앱 밖에 저장하지 않는다. */
internal fun resourceStickerKey(@DrawableRes imageResId: Int): String =
    "$ResourceStickerKeyPrefix$imageResId"

private const val FileStickerKeyPrefix = "file:"

internal fun fileStickerKey(path: String): String = "$FileStickerKeyPrefix$path"

internal fun stickerFilePath(stickerKey: String): String? =
    if (stickerKey.startsWith(prefix = FileStickerKeyPrefix)) {
        stickerKey.removePrefix(prefix = FileStickerKeyPrefix)
    } else {
        null
    }

private const val UrlStickerKeyPrefix = "url:"

internal fun urlStickerKey(url: String): String = "$UrlStickerKeyPrefix$url"

internal fun stickerUrl(stickerKey: String): String? =
    if (stickerKey.startsWith(prefix = UrlStickerKeyPrefix)) {
        stickerKey.removePrefix(prefix = UrlStickerKeyPrefix)
    } else {
        null
    }

@DrawableRes
internal fun stickerDrawableRes(stickerKey: String): Int =
    requireNotNull(
        value = stickerKey.removePrefix(prefix = ResourceStickerKeyPrefix).toIntOrNull()
    ) {
        "리소스 스티커 키가 아니다: $stickerKey"
    }
