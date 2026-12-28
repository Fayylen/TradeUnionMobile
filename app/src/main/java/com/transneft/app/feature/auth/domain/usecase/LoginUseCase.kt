package com.transneft.app.feature.auth.domain.usecase

import com.transneft.app.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(login: String, password: String) =
        repository.login(login = login, password = password)
}
