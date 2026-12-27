package com.hachiware.scoop.feature.sticker.impl

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

private const val SharedStickerDirName = "shared_stickers"
private const val FileProviderAuthoritySuffix = ".fileprovider"
private const val InstagramPackageName = "com.instagram.android"
private const val CopyConnectTimeoutMillis = 10_000
private const val CopyReadTimeoutMillis = 10_000

/**
 * 스티커 drawable 리소스를 캐시 PNG 파일로 저장한 뒤 [FileProvider] URI를 기기 클립보드에 복사한다.
 */
internal suspend fun copyStickerToClipboard(
    context: Context,
    imageResId: Int,
    label: String,
): Boolean {
    val contentUri = withContext(context = Dispatchers.IO) {
        runCatching {
            val drawable = ContextCompat.getDrawable(context, imageResId) ?: return@runCatching null
            val bitmap = drawable.toBitmap()
            val cacheDir = File(context.cacheDir, SharedStickerDirName).apply { mkdirs() }
            val imageFile = File(cacheDir, "sticker_$imageResId.png")
            FileOutputStream(imageFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            FileProvider.getUriForFile(
                context,
                "${context.packageName}$FileProviderAuthoritySuffix",
                imageFile,
            )
        }.getOrNull()
    } ?: return false

    val clipboardManager = context.getSystemService(ClipboardManager::class.java) ?: return false
    clipboardManager.setPrimaryClip(
        ClipData.newUri(context.contentResolver, label, contentUri),
    )
    return true
}

/**
 * 원격 URL 스티커 이미지를 캐시 PNG 파일로 저장한 뒤 [FileProvider] URI를 기기 클립보드에 복사한다.
 */
internal suspend fun copyStickerUrlToClipboard(
    context: Context,
    imageUrl: String,
    label: String,
): Boolean {
    val contentUri = withContext(context = Dispatchers.IO) {
        runCatching {
            val cacheDir = File(context.cacheDir, SharedStickerDirName).apply { mkdirs() }
            val fileHash = imageUrl.hashCode().toUInt().toString(radix = 16)
            val imageFile = File(cacheDir, "sticker_url_$fileHash.png")
            val connection = (URL(imageUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = CopyConnectTimeoutMillis
                readTimeout = CopyReadTimeoutMillis
                instanceFollowRedirects = true
            }
            try {
                connection.inputStream.use { input ->
                    FileOutputStream(imageFile).use { output ->
                        input.copyTo(out = output)
                    }
                }
            } finally {
                connection.disconnect()
            }
            FileProvider.getUriForFile(
                context,
                "${context.packageName}$FileProviderAuthoritySuffix",
                imageFile,
            )
        }.getOrNull()
    } ?: return false

    val clipboardManager = context.getSystemService(ClipboardManager::class.java) ?: return false
    clipboardManager.setPrimaryClip(
        ClipData.newUri(context.contentResolver, label, contentUri),
    )
    return true
}

/** 인스타그램 앱이 설치되어 있으면 실행하고, 없으면 플레이 스토어로 이동한다. */
internal fun openInstagramApp(context: Context) {
    val launchIntent = context.packageManager.getLaunchIntentForPackage(InstagramPackageName)
    if (launchIntent != null) {
        context.startActivity(launchIntent)
        return
    }
    val storeUrls = listOf(
        "market://details?id=$InstagramPackageName",
        "https://play.google.com/store/apps/details?id=$InstagramPackageName",
    )
    for (url in storeUrls) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
            return
        } catch (exception: ActivityNotFoundException) {
            Log.w("StickerClipboard", "$url 를 열 앱이 없다.", exception)
        }
    }
}

private fun Drawable.toBitmap(): Bitmap {
    if (this is BitmapDrawable && bitmap != null) {
        return bitmap
    }
    val width = intrinsicWidth.coerceAtLeast(minimumValue = 1)
    val height = intrinsicHeight.coerceAtLeast(minimumValue = 1)
    val bitmap = createBitmap(width = width, height = height, config = Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bitmap
}
