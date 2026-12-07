package com.hachiware.scoop.feature.sample.demo

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** 피처 단독 실행 시 샘플 의존성을 구성하는 Hilt 진입점. */
@HiltAndroidApp
class SampleDemoApplication : Application()
