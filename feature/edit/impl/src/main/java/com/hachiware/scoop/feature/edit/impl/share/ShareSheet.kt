package com.hachiware.scoop.feature.edit.impl.share

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri

private const val ShareImageMimeType = "image/jpeg"

/** 이미지를 받을 앱을 고르는 시스템 공유 시트를 연다. [imageUri]는 FileProvider가 내준 URI여야 한다. */
internal fun Context.openShareSheet(imageUri: String) {
    val uri = imageUri.toUri()
    // 공유 시트의 미리보기와 선택한 앱의 읽기 권한은 ClipData를 기준으로 부여된다.
    val sendIntent = Intent(Intent.ACTION_SEND)
        .setType(ShareImageMimeType)
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    sendIntent.clipData = ClipData.newRawUri(null, uri)
    try {
        startActivity(Intent.createChooser(sendIntent, null))
    } catch (exception: ActivityNotFoundException) {
        Log.w("ShareSheet", "공유 시트를 열지 못했다.", exception)
    }
}
