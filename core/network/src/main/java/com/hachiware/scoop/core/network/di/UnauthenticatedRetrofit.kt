package com.hachiware.scoop.core.network.di

import javax.inject.Qualifier

/** 인증 헤더 및 토큰 갱신 Authenticator를 거치지 않는 Retrofit 인스턴스 한정자다. */
@Qualifier
@Retention(value = AnnotationRetention.BINARY)
annotation class UnauthenticatedRetrofit
