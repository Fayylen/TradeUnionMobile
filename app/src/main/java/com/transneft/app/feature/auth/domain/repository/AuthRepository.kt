package com.transneft.app.feature.auth.domain.repository

import com.transneft.app.core.common.AppResult
import com.transneft.app.feature.auth.domain.model.AuthSession
import com.transneft.app.feature.auth.domain.model.RegistrationCaptcha
import com.transneft.app.feature.auth.domain.model.RegistrationChallenge
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeAuthorizationState(): Flow<Boolean>
    suspend fun login(login: String, password: String): AppResult<AuthSession>
    suspend fun loadRegistrationCaptcha(): AppResult<RegistrationCaptcha>
    suspend fun register(fullName: String, employeeNumber: String, phone: String, captchaAnswer: String, captchaToken: String): AppResult<RegistrationChallenge>
    suspend fun verifyRegistration(pendingToken: String, smsCode: String): AppResult<Unit>
    suspend fun resendRegistrationCode(pendingToken: String): AppResult<RegistrationChallenge>
    suspend fun validateSession(): AppResult<Unit>
    suspend fun logout()
}
