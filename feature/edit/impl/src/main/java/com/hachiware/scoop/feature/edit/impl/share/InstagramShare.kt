package com.hachiware.scoop.feature.edit.impl.share

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri

private const val InstagramPackageName = "com.instagram.android"
private const val AddToStoryAction = "com.instagram.share.ADD_TO_STORY"

/** 인스타그램이 설치되어 있고 실행할 수 있는지 확인한다. 사용 중지한 경우에는 false다. */
internal fun Context.isInstagramInstalled(): Boolean =
    packageManager.getLaunchIntentForPackage(InstagramPackageName) != null

/**
 * [imageUri]의 JPG를 배경으로 스토리 작성 화면을 여는 Intent다.
 * [Meta의 Sharing to Stories](https://developers.facebook.com/docs/instagram-platform/sharing-to-stories/) 규격을 따른다.
 * 문서상 [facebookAppId]는 필수이며, 없으면 인스타그램이 공유를 거절할 수 있다. 결과를 받는 방식으로 실행해야 한다.
 */
internal fun instagramStoryIntent(imageUri: String, facebookAppId: String): Intent =
    Intent(AddToStoryAction)
        .setPackage(InstagramPackageName)
        .setDataAndType(imageUri.toUri(), "image/jpeg")
        .putExtra("source_application", facebookAppId)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

/** 플레이 스토어의 인스타그램 페이지를 연다. 스토어 앱이 없으면 웹 페이지를 열고, 그것도 못 열면 아무것도 하지 않는다. */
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
