package com.transneft.app.feature.auth.presentation

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isSuccess: Boolean = false,
    val registrationStep: RegistrationStep = RegistrationStep.Form,
    val captchaQuestion: String = "",
    val captchaToken: String = "",
    val pendingToken: String = "",
    val registrationPhone: String = "",
)
