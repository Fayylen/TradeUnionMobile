package com.transneft.app.feature.auth.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AuthRequestDto(
    @SerializedName("login")
    val login: String? = null,
    @SerializedName("password")
    val password: String? = null,
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("phone")
    val phone: String? = null,
    @SerializedName("employee_number")
    val employeeNumber: String? = null,
    @SerializedName("full_name")
    val fullName: String? = null,
    @SerializedName("captcha_answer")
    val captchaAnswer: String? = null,
    @SerializedName("captcha_token")
    val captchaToken: String? = null,
    @SerializedName("pending_token")
    val pendingToken: String? = null,
    @SerializedName("sms_code")
    val smsCode: String? = null,
)

data class RefreshRequestDto(
    @SerializedName("refresh_token")
    val refreshToken: String,
)

data class AuthResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: AuthDataDto?,
    @SerializedName("error")
    val error: String?,
)

data class AuthDataDto(
    @SerializedName("user")
    val user: UserDto?,
    @SerializedName("tokens")
    val tokens: TokensDto?,
)

data class UserDto(
    @SerializedName("id")
    val id: Long,
    @SerializedName("login")
    val login: String,
    @SerializedName("email")
    val email: String,
)

data class TokensDto(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("refresh_token")
    val refreshToken: String,
)

data class AuthUserProfileResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: AuthUserProfileDto?,
    @SerializedName("error")
    val error: String?,
)

data class AuthUserProfileDto(
    @SerializedName("id")
    val id: Long,
    @SerializedName("login")
    val login: String,
    @SerializedName("email")
    val email: String,
)

data class RegistrationCaptchaResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: RegistrationCaptchaDto?,
    @SerializedName("error")
    val error: String?,
)

data class RegistrationCaptchaDto(
    @SerializedName("question")
    val question: String,
    @SerializedName("token")
    val token: String,
    @SerializedName("expires_at")
    val expiresAt: String? = null,
)

data class RegistrationChallengeResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: RegistrationChallengeDto?,
    @SerializedName("error")
    val error: String?,
)

data class RegistrationChallengeDto(
    @SerializedName("pending_token")
    val pendingToken: String,
    @SerializedName("phone")
    val phone: String? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("expires_in")
    val expiresIn: Int? = null,
    @SerializedName("resend_in")
    val resendIn: Int? = null,
)

data class RegistrationVerificationResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: RegistrationVerificationDto?,
    @SerializedName("error")
    val error: String?,
)

data class RegistrationVerificationDto(
    @SerializedName("request_id")
    val requestId: Long? = null,
    @SerializedName("message")
    val message: String? = null,
)
