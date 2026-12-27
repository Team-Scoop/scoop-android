package com.hachiware.scoop.data.auth.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.hachiware.scoop.core.network.auth.AuthTokenProvider
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/** 서비스 인증 토큰을 로컬 Preferences DataStore에 보관한다. */
internal interface AuthLocalDataSource : AuthTokenProvider {
    suspend fun getRefreshToken(): String?

    suspend fun saveTokens(
        accessToken: String,
        refreshToken: String,
    )

    suspend fun clearTokens()
}

internal class DefaultAuthLocalDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : AuthLocalDataSource {
    // 저장소에서 삭제하지 못한 토큰도 다음 로그인 전에는 요청과 재발급에 사용하지 않는다.
    @Volatile
    private var tokensInvalidated = false

    override suspend fun getAccessToken(): String? = readToken(key = AccessTokenKey)

    override suspend fun getRefreshToken(): String? = readToken(key = RefreshTokenKey)

    private suspend fun readToken(key: Preferences.Key<String>): String? {
        if (tokensInvalidated) return null
        val preferences = dataStore.data.firstOrNull() ?: return null
        // 저장소를 읽는 도중에도 로그아웃이 완료될 수 있다.
        return if (tokensInvalidated) null else preferences[key]
    }

    override suspend fun saveTokens(
        accessToken: String,
        refreshToken: String,
    ) {
        dataStore.edit { preferences ->
            preferences[AccessTokenKey] = accessToken
            preferences[RefreshTokenKey] = refreshToken
        }
        tokensInvalidated = false
    }

    override suspend fun clearTokens() {
        tokensInvalidated = true
        dataStore.edit { preferences ->
            preferences.remove(key = AccessTokenKey)
            preferences.remove(key = RefreshTokenKey)
        }
    }

    private companion object {
        val AccessTokenKey = stringPreferencesKey(name = "auth_access_token")
        val RefreshTokenKey = stringPreferencesKey(name = "auth_refresh_token")
    }
}
