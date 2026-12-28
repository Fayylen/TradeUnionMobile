package com.transneft.app.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.transneft.app.core.common.AppResult
import com.transneft.app.feature.auth.domain.usecase.LoadRegistrationCaptchaUseCase
import com.transneft.app.feature.auth.domain.usecase.LoginUseCase
import com.transneft.app.feature.auth.domain.usecase.RegisterUseCase
import com.transneft.app.feature.auth.domain.usecase.ResendRegistrationCodeUseCase
import com.transneft.app.feature.auth.domain.usecase.VerifyRegistrationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val loadRegistrationCaptchaUseCase: LoadRegistrationCaptchaUseCase,
    private val registerUseCase: RegisterUseCase,
    private val verifyRegistrationUseCase: VerifyRegistrationUseCase,
    private val resendRegistrationCodeUseCase: ResendRegistrationCodeUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(phone: String, employeeNumber: String) {
        if (phone.isBlank() || employeeNumber.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Заполните номер телефона и табельный номер") }
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, infoMessage = null)
            when (val result = loginUseCase(phone.trim(), employeeNumber.trim())) {
                is AppResult.Success -> _uiState.value = AuthUiState(isSuccess = true)
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }

    fun prepareRegistration() {
        val state = _uiState.value
        if (state.captchaQuestion.isNotBlank() || state.isLoading) {
            return
        }

        refreshRegistrationCaptcha()
    }

    fun refreshRegistrationCaptcha() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    infoMessage = null,
                    registrationStep = RegistrationStep.Form,
                    pendingToken = "",
                    registrationPhone = "",
                )
            }
            when (val result = loadRegistrationCaptchaUseCase()) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        captchaQuestion = result.data.question,
                        captchaToken = result.data.token,
                    )
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun register(
        fullName: String,
        employeeNumber: String,
        phone: String,
        captchaAnswer: String,
    ) {
        val normalizedFullName = fullName.trim().replace(Regex("\\s+"), " ")
        val normalizedEmployeeNumber = employeeNumber.filter(Char::isDigit)
        val normalizedPhone = phone.trim()
        val normalizedCaptchaAnswer = captchaAnswer.trim()
        val captchaToken = _uiState.value.captchaToken

        when {
            normalizedFullName.isBlank() || normalizedEmployeeNumber.isBlank() || normalizedPhone.isBlank() || normalizedCaptchaAnswer.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Заполните ФИО, табельный номер, телефон и ответ на контрольный вопрос") }
                return
            }
            normalizedEmployeeNumber.length != 8 -> {
                _uiState.update { it.copy(errorMessage = "Табельный номер должен состоять ровно из 8 цифр") }
                return
            }
            captchaToken.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Не удалось загрузить контрольный вопрос. Обновите его и попробуйте снова.") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (
                val result = registerUseCase(
                    fullName = normalizedFullName,
                    employeeNumber = normalizedEmployeeNumber,
                    phone = normalizedPhone,
                    captchaAnswer = normalizedCaptchaAnswer,
                    captchaToken = captchaToken,
                )
            ) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        registrationStep = RegistrationStep.VerifySms,
                        pendingToken = result.data.pendingToken,
                        registrationPhone = result.data.phone,
                        infoMessage = result.data.message,
                        errorMessage = null,
                    )
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun verifyRegistrationCode(smsCode: String) {
        val pendingToken = _uiState.value.pendingToken
        if (pendingToken.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Сессия регистрации истекла. Заполните форму заново.") }
            return
        }

        if (smsCode.filter(Char::isDigit).length != 6) {
            _uiState.update { it.copy(errorMessage = "Введите корректный 6-значный код из SMS") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (val result = verifyRegistrationUseCase(pendingToken, smsCode.filter(Char::isDigit))) {
                is AppResult.Success -> _uiState.value = AuthUiState(isSuccess = true)
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun resendRegistrationCode() {
        val pendingToken = _uiState.value.pendingToken
        if (pendingToken.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Сессия регистрации истекла. Заполните форму заново.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (val result = resendRegistrationCodeUseCase(pendingToken)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        pendingToken = result.data.pendingToken,
                        registrationPhone = result.data.phone,
                        infoMessage = result.data.message,
                    )
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun returnToRegistrationForm() {
        _uiState.update {
            it.copy(
                registrationStep = RegistrationStep.Form,
                pendingToken = "",
                registrationPhone = "",
                infoMessage = null,
                errorMessage = null,
            )
        }
        refreshRegistrationCaptcha()
    }

    fun consumeSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
