package com.hachiware.scoop.domain.auth.usecase

import com.hachiware.scoop.data.auth.repository.AuthRepository
import javax.inject.Inject

class WithdrawUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke() = authRepository.withdraw()
}
