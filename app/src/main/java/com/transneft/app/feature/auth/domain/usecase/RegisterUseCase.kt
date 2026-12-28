package com.transneft.app.feature.auth.domain.usecase

import com.transneft.app.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(
        fullName: String,
        employeeNumber: String,
        phone: String,
        captchaAnswer: String,
        captchaToken: String,
    ) = repository.register(
        fullName = fullName,
        employeeNumber = employeeNumber,
        phone = phone,
        captchaAnswer = captchaAnswer,
        captchaToken = captchaToken,
    )
}
