package com.hachiware.scoop.feature.archive.impl

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.core.content.FileProvider
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/** 호스트 앱의 FileProvider가 내줄 수 있는 캐시 폴더다. */
private const val SharedStickerDirName = "shared_stickers"
private const val FileProviderAuthoritySuffix = ".fileprovider"
private const val LogTag = "ArchiveSticker"

/**
 * 편집기가 읽을 스티커 파일을 돌려준다. 이미 파일이면 그대로 쓰고, 아니면 캐시에 PNG로 만든다.
 * 이미지를 읽거나 쓰지 못하면 `null`이다.
 */
internal suspend fun stickerImageFile(context: Context, sticker: ArchiveStickerItem): File? =
    sticker.imageModel as? File ?: cacheStickerImage(context = context, sticker = sticker)

/** 캐시에 둔 스티커는 사진을 고르는 동안 시스템이 지울 수 있어, 아직 읽을 수 있는 파일의 경로만 남긴다. */
internal fun List<String>.readableFilePaths(): List<String> =
    filter { path -> File(path).run { canRead() && length() > 0L } }

/** 스티커 이미지를 기기 클립보드에 복사하고, 복사했는지 돌려준다. */
internal suspend fun copyStickerToClipboard(context: Context, sticker: ArchiveStickerItem): Boolean {
    // 나만의 스티커 파일은 FileProvider가 내줄 수 없는 곳에 있어 캐시에 옮겨 담는다.
    val file = cacheStickerImage(context = context, sticker = sticker) ?: return false
    val uri =
        FileProvider.getUriForFile(context, context.packageName + FileProviderAuthoritySuffix, file)
    val clipboardManager = context.getSystemService(ClipboardManager::class.java) ?: return false
    clipboardManager.setPrimaryClip(ClipData.newUri(context.contentResolver, sticker.contentDescription, uri))
    return true
}

private suspend fun cacheStickerImage(context: Context, sticker: ArchiveStickerItem): File? {
    val request = ImageRequest.Builder(context = context)
        .data(data = sticker.imageModel)
        // 하드웨어 비트맵은 파일로 압축할 수 없다.
        .allowHardware(enable = false)
        .build()
    val result = SingletonImageLoader.get(context = context).execute(request = request)
    val image = (result as? SuccessResult)?.image
    if (image == null) {
        Log.w(LogTag, "스티커 이미지를 읽지 못했다.")
        return null
    }

    return withContext(context = Dispatchers.IO) {
        try {
            val directory = File(context.cacheDir, SharedStickerDirName).apply { mkdirs() }
            val file = File(directory, "archive_${sticker.key}.png")
            file.outputStream().use { output ->
                if (!image.toBitmap().compress(Bitmap.CompressFormat.PNG, 100, output)) {
                    throw IOException("스티커 이미지를 쓰지 못했다.")
                }
            }
            file
        } catch (exception: IOException) {
            Log.w(LogTag, "스티커 파일을 만들지 못했다.", exception)
            null
        }
    }
}
