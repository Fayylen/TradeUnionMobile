package com.transneft.app.feature.auth.domain.usecase

import com.transneft.app.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class ResendRegistrationCodeUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(pendingToken: String) =
        repository.resendRegistrationCode(pendingToken)
}
