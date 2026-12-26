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

/** 편집기가 캐시 정리 후에도 다시 읽을 수 있는 원본이다. */
class ArchiveStickerSource internal constructor(
    val imageResId: Int? = null,
    val imagePath: String? = null,
)

// TODO: 보관한 스티커와 템플릿 조회 API를 연결하면 원격 URL도 받는다. 지금은 앱 리소스와 기기 파일만 받아서,
//  URL이 오면 '내 사진으로 꾸미기'가 실패한다. 편집하는 동안 지워지지 않도록 캐시가 아닌 곳에 내려받아 넘긴다.
internal fun stickerSource(value: String, packageName: String): ArchiveStickerSource? {
    val prefix = "android.resource://$packageName/"
    if (value.startsWith(prefix = prefix)) {
        val id = value.removePrefix(prefix = prefix).toIntOrNull() ?: return null
        return if (id > 0) ArchiveStickerSource(imageResId = id) else null
    }
    val file = File(value)
    if (!file.isAbsolute || !file.isFile || !file.canRead() || file.length() == 0L) return null
    return ArchiveStickerSource(imagePath = value)
}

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
