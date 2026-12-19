package com.hachiware.scoop.feature.intake.demo

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** 피처 단독 실행 시 가져오기 의존성을 구성하는 Hilt 진입점. */
@HiltAndroidApp
class IntakeDemoApplication : Application()
