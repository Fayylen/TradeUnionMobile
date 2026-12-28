package com.transneft.app.feature.auth.data.repository

import com.transneft.app.core.common.AppResult
import com.transneft.app.core.common.apiTextOr
import com.transneft.app.feature.auth.data.local.AuthTokenStorage
import com.transneft.app.feature.auth.data.remote.AuthApi
import com.transneft.app.feature.auth.data.remote.dto.AuthRequestDto
import com.transneft.app.feature.auth.domain.model.AuthSession
import com.transneft.app.feature.auth.domain.model.RegistrationCaptcha
import com.transneft.app.feature.auth.domain.model.RegistrationChallenge
import com.transneft.app.feature.auth.domain.repository.AuthRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenStorage: AuthTokenStorage,
) : AuthRepository {

    override fun observeAuthorizationState(): Flow<Boolean> =
        tokenStorage.observeAuthorizationState()

    override suspend fun login(login: String, password: String): AppResult<AuthSession> =
        runCatching {
            authApi.login(
                request = AuthRequestDto(
                    phone = login,
                    employeeNumber = password,
                )
            )
        }.fold(
            onSuccess = { response ->
                if (!response.isSuccessful) {
                    return@fold AppResult.Error(
                        when (response.code()) {
                            401 -> "Неверный номер телефона или табельный номер"
                            422 -> "Заполните номер телефона и табельный номер"
                            else -> "Ошибка соединения с сервером"
                        }
                    )
                }

                val payload = response.body()
                val data = payload?.data
                val tokens = data?.tokens
                val user = data?.user

                if (payload?.ok != true || data == null || tokens == null || user == null) {
                    AppResult.Error(payload?.error.apiTextOr("Не удалось выполнить вход"))
                } else {
                    tokenStorage.saveTokens(
                        accessToken = tokens.accessToken,
                        refreshToken = tokens.refreshToken,
                    )
                    AppResult.Success(
                        AuthSession(
                            userId = user.id,
                            login = user.login,
                            email = user.email,
                            accessToken = tokens.accessToken,
                            refreshToken = tokens.refreshToken,
                        )
                    )
                }
            },
            onFailure = {
                AppResult.Error(it.message.apiTextOr("Ошибка соединения с сервером"))
            }
        )

    override suspend fun loadRegistrationCaptcha(): AppResult<RegistrationCaptcha> =
        runCatching {
            authApi.registrationCaptcha()
        }.fold(
            onSuccess = { response ->
                if (!response.isSuccessful) {
                    return@fold AppResult.Error("Ошибка соединения с сервером")
                }

                val payload = response.body()
                val data = payload?.data
                if (payload?.ok != true || data == null) {
                    AppResult.Error(payload?.error.apiTextOr("Не удалось загрузить контрольный вопрос"))
                } else {
                    AppResult.Success(
                        RegistrationCaptcha(
                            question = data.question,
                            token = data.token,
                        )
                    )
                }
            },
            onFailure = {
                AppResult.Error(it.message.apiTextOr("Ошибка соединения с сервером"))
            }
        )

    override suspend fun register(
        fullName: String,
        employeeNumber: String,
        phone: String,
        captchaAnswer: String,
        captchaToken: String,
    ): AppResult<RegistrationChallenge> =
        runCatching {
            authApi.startRegistration(
                request = AuthRequestDto(
                    fullName = fullName,
                    employeeNumber = employeeNumber,
                    phone = phone,
                    captchaAnswer = captchaAnswer,
                    captchaToken = captchaToken,
                )
            )
        }.fold(
            onSuccess = { response ->
                if (!response.isSuccessful) {
                    return@fold AppResult.Error(
                        when (response.code()) {
                            409 -> response.body()?.error.apiTextOr("Заявка с такими данными уже существует")
                            422 -> response.body()?.error.apiTextOr("Заполните обязательные поля корректно")
                            else -> response.body()?.error.apiTextOr("Ошибка соединения с сервером")
                        }
                    )
                }

                val payload = response.body()
                val data = payload?.data
                if (payload?.ok != true || data == null) {
                    AppResult.Error(payload?.error.apiTextOr("Не удалось начать регистрацию"))
                } else {
                    AppResult.Success(
                        RegistrationChallenge(
                            pendingToken = data.pendingToken,
                            phone = data.phone.orEmpty(),
                            message = data.message ?: "Код подтверждения отправлен по SMS.",
                        )
                    )
                }
            },
            onFailure = {
                AppResult.Error(it.message.apiTextOr("Ошибка соединения с сервером"))
            }
        )

    override suspend fun verifyRegistration(pendingToken: String, smsCode: String): AppResult<Unit> =
        runCatching {
            authApi.verifyRegistration(
                request = AuthRequestDto(
                    pendingToken = pendingToken,
                    smsCode = smsCode,
                )
            )
        }.fold(
            onSuccess = { response ->
                if (!response.isSuccessful) {
                    return@fold AppResult.Error(
                        response.body()?.error.apiTextOr("Не удалось подтвердить код из SMS")
                    )
                }

                val payload = response.body()
                if (payload?.ok == true) {
                    AppResult.Success(Unit)
                } else {
                    AppResult.Error(payload?.error.apiTextOr("Не удалось подтвердить код из SMS"))
                }
            },
            onFailure = {
                AppResult.Error(it.message.apiTextOr("Ошибка соединения с сервером"))
            }
        )

    override suspend fun resendRegistrationCode(pendingToken: String): AppResult<RegistrationChallenge> =
        runCatching {
            authApi.resendRegistration(
                request = AuthRequestDto(
                    pendingToken = pendingToken,
                )
            )
        }.fold(
            onSuccess = { response ->
                if (!response.isSuccessful) {
                    return@fold AppResult.Error(
                        response.body()?.error.apiTextOr("Не удалось отправить код повторно")
                    )
                }

                val payload = response.body()
                val data = payload?.data
                if (payload?.ok != true || data == null) {
                    AppResult.Error(payload?.error.apiTextOr("Не удалось отправить код повторно"))
                } else {
                    AppResult.Success(
                        RegistrationChallenge(
                            pendingToken = data.pendingToken,
                            phone = data.phone.orEmpty(),
                            message = data.message ?: "Новый код отправлен по SMS.",
                        )
                    )
                }
            },
            onFailure = {
                AppResult.Error(it.message.apiTextOr("Ошибка соединения с сервером"))
            }
        )

    override suspend fun validateSession(): AppResult<Unit> {
        val accessToken = tokenStorage.getAccessToken()
        val refreshToken = tokenStorage.getRefreshToken()

        if (accessToken.isNullOrBlank() && refreshToken.isNullOrBlank()) {
            tokenStorage.clearTokens()
            return AppResult.Error("Сессия не найдена")
        }

        return runCatching {
            authApi.me()
        }.fold(
            onSuccess = { response ->
                if (!response.isSuccessful) {
                    tokenStorage.clearTokens()
                    return@fold AppResult.Error("Сессия истекла")
                }

                val payload = response.body()
                if (payload?.ok == true && payload.data != null) {
                    AppResult.Success(Unit)
                } else {
                    tokenStorage.clearTokens()
                    AppResult.Error(payload?.error.apiTextOr("Сессия истекла"))
                }
            },
            onFailure = { throwable ->
                when (throwable) {
                    is IOException -> AppResult.Error("Не удалось проверить сессию")
                    else -> AppResult.Error(throwable.message.apiTextOr("Ошибка соединения с сервером"))
                }
            }
        )
    }

    override suspend fun logout() {
        tokenStorage.clearTokens()
    }
}
