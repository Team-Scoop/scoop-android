package com.hachiware.scoop.core.common.network

import java.io.IOException

/** 네트워크 요청을 반복해도 해결되지 않는 오류를 OkHttp 호출자에게 전달한다. */
class NonRetryableIOException(message: String, cause: Exception) : IOException(message, cause)
