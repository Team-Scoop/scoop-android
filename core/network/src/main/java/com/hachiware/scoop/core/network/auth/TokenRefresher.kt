package com.hachiware.scoop.core.network.auth

/** 만료된 서비스 액세스 토큰을 리프레시 토큰으로 재발급한다. */
interface TokenRefresher {
    /** 새 토큰을 발급·저장한 뒤 새 액세스 토큰을 반환한다. 서버가 재발급을 거절하면 null을 반환하고, 연결 실패나 서버 오류는 IOException을 던진다. */
    suspend fun refreshAccessToken(): String?
}
