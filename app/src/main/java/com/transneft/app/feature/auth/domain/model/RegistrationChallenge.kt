package com.transneft.app.feature.auth.domain.model

data class RegistrationChallenge(
    val pendingToken: String,
    val phone: String,
    val message: String,
)
