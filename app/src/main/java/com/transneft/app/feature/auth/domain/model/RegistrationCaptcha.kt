package com.transneft.app.feature.auth.domain.model

data class RegistrationCaptcha(
    val question: String,
    val token: String,
)
