package com.transneft.app.feature.auth.domain.model

data class AuthSession(
    val userId: Long,
    val login: String,
    val email: String,
    val accessToken: String,
    val refreshToken: String,
)
