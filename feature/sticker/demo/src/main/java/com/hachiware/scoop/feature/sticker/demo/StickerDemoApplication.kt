package com.hachiware.scoop.feature.sticker.demo

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** 피처 단독 실행 시 스티커 의존성을 구성하는 Hilt 진입점. */
@HiltAndroidApp
class StickerDemoApplication : Application()
