package com.hachiware.scoop.feature.edit.impl.component

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import java.util.concurrent.ConcurrentHashMap

// 캔버스에 올린 파일 스티커만 담는다. 목록의 썸네일은 Coil이 줄여 읽는다.
private val fileStickers = ConcurrentHashMap<String, Bitmap>()

/** 파일 스티커를 원본 크기로 읽는다. 파일이 없으면 null이다. */
internal fun loadFileSticker(path: String): Bitmap? =
    fileStickers[path] ?: BitmapFactory.decodeFile(path)?.also { bitmap -> fileStickers[path] = bitmap }

/** 리소스와 파일 스티커를 같은 방식으로 그린다. */
@Composable
internal fun rememberStickerPainter(stickerKey: String): Painter {
    val path = stickerFilePath(stickerKey = stickerKey)
        ?: return painterResource(id = stickerDrawableRes(stickerKey = stickerKey))
    return remember(key1 = path) {
        loadFileSticker(path = path)?.let { bitmap -> BitmapPainter(image = bitmap.asImageBitmap()) }
            ?: ColorPainter(color = Color.Transparent)
    }
}
