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
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** 호스트 앱의 FileProvider가 내줄 수 있는 캐시 폴더다. */
private const val SharedStickerDirName = "shared_stickers"

/** 편집하는 동안 지워지지 않도록 원격 스티커를 내려받는 앱 전용 폴더다. */
private const val DownloadedStickerDirName = "downloaded_stickers"
private const val FileProviderAuthoritySuffix = ".fileprovider"
private const val LogTag = "ArchiveSticker"

/** 편집기가 캐시 정리 후에도 다시 읽을 수 있는 원본이다. */
class ArchiveStickerSource internal constructor(
    val imageResId: Int? = null,
    val imagePath: String? = null,
)

/** 앱 리소스와 기기 파일만 받는다. 원격 이미지는 [prepareStickerValue]로 먼저 내려받는다. */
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

/** 편집기에 넘길 리소스 URI나 파일 경로를 반환한다. 원격 이미지는 내려받고, 실패하면 `null`이다. */
internal suspend fun prepareStickerValue(context: Context, sticker: ArchiveStickerItem): String? =
    when (val model = sticker.imageModel) {
        is File -> model.absolutePath
        is String -> if (isRemoteImage(value = model)) {
            // TODO: 내려받은 파일을 언제 지울지 정한다. 지금은 같은 이미지를 다시 받지 않고 계속 쓴다.
            val directory = File(context.filesDir, DownloadedStickerDirName)
            val file = File(directory, "${sticker.key}_${model.hashCode()}.png")
            val prepared = if (file.isFile) file else writeStickerImage(context = context, sticker = sticker, file = file)
            prepared?.absolutePath
        } else {
            model
        }

        else -> null
    }

internal fun isRemoteImage(value: String): Boolean =
    value.startsWith(prefix = "https://", ignoreCase = true) || value.startsWith(prefix = "http://", ignoreCase = true)

/** 스티커 이미지를 기기 클립보드에 복사하고, 복사했는지 돌려준다. */
internal suspend fun copyStickerToClipboard(context: Context, sticker: ArchiveStickerItem): Boolean {
    // 나만의 스티커 파일은 FileProvider가 내줄 수 없는 곳에 있어 캐시에 옮겨 담는다.
    val target = File(File(context.cacheDir, SharedStickerDirName), "archive_${sticker.key}.png")
    val file = writeStickerImage(context = context, sticker = sticker, file = target) ?: return false
    val uri =
        FileProvider.getUriForFile(context, context.packageName + FileProviderAuthoritySuffix, file)
    val clipboardManager = context.getSystemService(ClipboardManager::class.java) ?: return false
    clipboardManager.setPrimaryClip(ClipData.newUri(context.contentResolver, sticker.contentDescription, uri))
    return true
}

/** 다 쓴 파일만 [file]에 놓아, 도중에 멈춰도 깨진 이미지가 남지 않게 한다. */
private suspend fun writeStickerImage(context: Context, sticker: ArchiveStickerItem, file: File): File? {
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
        var temp: File? = null
        try {
            val directory = requireNotNull(value = file.parentFile).apply { mkdirs() }
            val written = File.createTempFile("sticker-", ".tmp", directory).also { temp = it }
            written.outputStream().use { output ->
                if (!image.toBitmap().compress(Bitmap.CompressFormat.PNG, 100, output)) {
                    throw IOException("스티커 이미지를 쓰지 못했다.")
                }
            }
            Files.move(written.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
            file
        } catch (exception: IOException) {
            Log.w(LogTag, "스티커 파일을 만들지 못했다.", exception)
            null
        } finally {
            temp?.delete()
        }
    }
}
