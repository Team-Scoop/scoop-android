package com.hachiware.scoop.feature.edit.impl.component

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

private const val FileStickerCacheBytes = 16 * 1024 * 1024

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

/** 파일을 읽는 동안에는 null을 반환해 등장 애니메이션을 보류한다. */
@Composable
internal fun rememberStickerPainter(stickerKey: String): Painter? {
    val path = stickerFilePath(stickerKey = stickerKey)
        ?: return painterResource(id = stickerDrawableRes(stickerKey = stickerKey))
    var painter by remember(key1 = path) {
        mutableStateOf<Painter?>(value = fileStickers[path]?.let { BitmapPainter(image = it.asImageBitmap()) })
    }
    if (painter == null) {
        LaunchedEffect(key1 = path) {
            val bitmap = withContext(context = Dispatchers.IO) { loadFileSticker(path = path) }
            painter = bitmap?.let { BitmapPainter(image = it.asImageBitmap()) }
                ?: ColorPainter(color = Color.Transparent)
        }
    }
    return painter
}
