package com.hachiware.scoop.core.network.auth

/** 만료된 서비스 액세스 토큰을 리프레시 토큰으로 재발급한다. */
interface TokenRefresher {
    /** 새 토큰을 발급·저장한 뒤 새 액세스 토큰을 반환한다. 재발급 실패 시 null을 반환한다. */
    suspend fun refreshAccessToken(): String?
}
