package com.hachiware.scoop.data.auth.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.hachiware.scoop.core.network.auth.AuthTokenProvider
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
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
    override suspend fun getAccessToken(): String? =
        dataStore.data
            .map { preferences -> preferences[AccessTokenKey] }
            .firstOrNull()

    override suspend fun getRefreshToken(): String? =
        dataStore.data
            .map { preferences -> preferences[RefreshTokenKey] }
            .firstOrNull()

    override suspend fun saveTokens(
        accessToken: String,
        refreshToken: String,
    ) {
        dataStore.edit { preferences ->
            preferences[AccessTokenKey] = accessToken
            preferences[RefreshTokenKey] = refreshToken
        }
    }

    override suspend fun clearTokens() {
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
