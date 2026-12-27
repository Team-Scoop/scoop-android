package com.hachiware.scoop.feature.mypage.demo

import com.hachiware.scoop.data.auth.model.AuthTokenModel
import com.hachiware.scoop.data.auth.repository.AuthRepository
import com.hachiware.scoop.domain.auth.usecase.LogoutUseCase
import com.hachiware.scoop.domain.auth.usecase.WithdrawUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** 데모는 실제 서비스와 카카오 세션을 변경하지 않는다. */
@Module
@InstallIn(SingletonComponent::class)
internal object DemoAuthModule {
    private val repository = object : AuthRepository {
        override suspend fun loginWithKakao(kakaoAccessToken: String): AuthTokenModel =
            error(message = "마이페이지 데모에서는 로그인하지 않습니다.")

        override suspend fun logout() = Unit
        override suspend fun withdraw() = Unit
    }

    @Provides
    fun provideLogoutUseCase(): LogoutUseCase = LogoutUseCase(authRepository = repository)

    @Provides
    fun provideWithdrawUseCase(): WithdrawUseCase = WithdrawUseCase(authRepository = repository)
}
