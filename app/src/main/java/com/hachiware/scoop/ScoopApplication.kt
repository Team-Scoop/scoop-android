package com.hachiware.scoop

import android.app.Application
import com.kakao.sdk.common.KakaoSdk
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ScoopApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        KakaoSdk.init(
            context = this,
            appKey = BuildConfig.KAKAO_NATIVE_APP_KEY,
        )
    }
}
