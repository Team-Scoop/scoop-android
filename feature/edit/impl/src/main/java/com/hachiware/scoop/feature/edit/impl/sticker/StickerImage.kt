package com.hachiware.scoop.feature.edit.impl.sticker

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

// 템플릿 하나의 스티커를 한꺼번에 담지 못하면 크기를 재고 그리는 동안 같은 이미지를 다시 내려받는다.
private const val FileStickerCacheBytes = 64 * 1024 * 1024
private const val RemoteStickerConnectTimeoutMillis = 10_000
private const val RemoteStickerReadTimeoutMillis = 10_000

// 퇴출된 비트맵도 캔버스나 내보내기가 쓰고 있을 수 있으므로 직접 recycle하지 않는다.
private val fileStickers = object : LruCache<String, Bitmap>(FileStickerCacheBytes) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
}

// 외곽선과 캔버스가 동시에 요청해도 한 번만 디코딩한다. 캐시 조회는 이 잠금을 기다리지 않는다.
private val decodeLock = Any()

/** 백그라운드에서 파일 스티커를 원본 크기로 읽는다. 파일이 없으면 null이다. */
internal fun loadFileSticker(path: String): Bitmap? {
    fileStickers[path]?.let { return it }
    return synchronized(lock = decodeLock) {
        fileStickers[path] ?: BitmapFactory.decodeFile(path)?.also { bitmap ->
            fileStickers.put(path, bitmap)
        }
    }
}

/** 백그라운드에서 원격 URL 스티커를 원본 크기로 내려받아 디코딩한다. 실패하면 null이다. */
internal fun loadRemoteSticker(url: String): Bitmap? {
    fileStickers[url]?.let { return it }
    return synchronized(lock = decodeLock) {
        fileStickers[url] ?: runCatching {
            // 데모의 mock 스티커는 file URL이라 HTTP 연결이 아닐 수 있다.
            val connection = URL(url).openConnection().apply {
                connectTimeout = RemoteStickerConnectTimeoutMillis
                readTimeout = RemoteStickerReadTimeoutMillis
            }
            try {
                connection.inputStream.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            } finally {
                (connection as? HttpURLConnection)?.disconnect()
            }
        }.getOrNull()?.also { bitmap ->
            fileStickers.put(url, bitmap)
        }
    }
}

/** 원격 스티커를 읽지 못하면 [IOException]을 던진다. 취소되면 이미 받고 있던 이미지까지만 받고 멈춘다. */
internal suspend fun requireRemoteSticker(url: String): Bitmap =
    withContext(context = Dispatchers.IO) {
        loadRemoteSticker(url = url) ?: throw IOException("스티커 이미지를 읽지 못했다: $url")
    }

/** 파일이나 원격 이미지를 읽는 동안에는 null을 반환해 등장 애니메이션을 보류한다. */
@Composable
internal fun rememberStickerPainter(stickerKey: String): Painter? {
    val path = stickerFilePath(stickerKey = stickerKey)
    val url = stickerUrl(stickerKey = stickerKey)
    if (path == null && url == null) {
        return painterResource(id = stickerDrawableRes(stickerKey = stickerKey))
    }

    val cacheKey = path ?: requireNotNull(value = url)
    var painter by remember(key1 = cacheKey) {
        mutableStateOf<Painter?>(
            value = fileStickers[cacheKey]?.let { BitmapPainter(image = it.asImageBitmap()) },
        )
    }
    if (painter == null) {
        LaunchedEffect(key1 = cacheKey) {
            val bitmap = withContext(context = Dispatchers.IO) {
                if (path != null) {
                    loadFileSticker(path = path)
                } else {
                    loadRemoteSticker(url = requireNotNull(value = url))
                }
            }
            painter = bitmap?.let { BitmapPainter(image = it.asImageBitmap()) }
                ?: ColorPainter(color = Color.Transparent)
        }
    }
    return painter
}
