package com.hachiware.scoop.feature.edit.impl.share

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri

private const val InstagramPackageName = "com.instagram.android"
private const val AddToStoryAction = "com.instagram.share.ADD_TO_STORY"

internal fun Context.isInstagramInstalled(): Boolean =
    packageManager.getLaunchIntentForPackage(InstagramPackageName) != null

/**
 * [Meta의 Sharing to Stories](https://developers.facebook.com/docs/instagram-platform/sharing-to-stories/) 규격을 따른다.
 * 문서상 [facebookAppId]는 필수이며, 없으면 인스타그램이 공유를 거절할 수 있다. 결과를 받는 방식으로 실행해야 한다.
 */
internal fun instagramStoryIntent(imageUri: String, facebookAppId: String): Intent =
    Intent(AddToStoryAction)
        .setPackage(InstagramPackageName)
        .setDataAndType(imageUri.toUri(), "image/jpeg")
        .putExtra("source_application", facebookAppId)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

internal fun Context.openInstagramInPlayStore() {
    val pages = listOf(
        "market://details?id=$InstagramPackageName",
        "https://play.google.com/store/apps/details?id=$InstagramPackageName",
    )
    for (page in pages) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, page.toUri()))
            return
        } catch (exception: ActivityNotFoundException) {
            Log.w("InstagramShare", "$page 를 열 앱이 없다.", exception)
        }
    }
}
