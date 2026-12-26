package com.hachiware.scoop.domain.auth.usecase

import com.hachiware.scoop.data.auth.repository.AuthRepository
import com.hachiware.scoop.domain.auth.model.AuthToken
import com.hachiware.scoop.domain.auth.model.toAuthToken
import javax.inject.Inject

/** 카카오 액세스 토큰으로 서버 로그인을 요청하고 서비스 토큰을 반환한다. */
class LoginWithKakaoUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(kakaoAccessToken: String): AuthToken =
        authRepository.loginWithKakao(kakaoAccessToken = kakaoAccessToken).toAuthToken()
}
