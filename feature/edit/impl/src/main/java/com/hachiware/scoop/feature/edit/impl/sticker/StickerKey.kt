package com.hachiware.scoop.feature.edit.impl.sticker

import androidx.annotation.DrawableRes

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
