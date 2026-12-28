package com.transneft.app.feature.auth.data.remote

import com.transneft.app.feature.auth.data.remote.dto.AuthRequestDto
import com.transneft.app.feature.auth.data.remote.dto.AuthResponseDto
import com.transneft.app.feature.auth.data.remote.dto.AuthUserProfileResponseDto
import com.transneft.app.feature.auth.data.remote.dto.RegistrationCaptchaResponseDto
import com.transneft.app.feature.auth.data.remote.dto.RegistrationChallengeResponseDto
import com.transneft.app.feature.auth.data.remote.dto.RegistrationVerificationResponseDto
import com.transneft.app.feature.auth.data.remote.dto.RefreshRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @GET("app/v1/auth/register/captcha")
    suspend fun registrationCaptcha(): Response<RegistrationCaptchaResponseDto>

    @POST("app/v1/auth/login")
    suspend fun login(
        @Body request: AuthRequestDto,
    ): Response<AuthResponseDto>

    @POST("app/v1/auth/register/start")
    suspend fun startRegistration(
        @Body request: AuthRequestDto,
    ): Response<RegistrationChallengeResponseDto>

    @POST("app/v1/auth/register/verify")
    suspend fun verifyRegistration(
        @Body request: AuthRequestDto,
    ): Response<RegistrationVerificationResponseDto>

    @POST("app/v1/auth/register/resend")
    suspend fun resendRegistration(
        @Body request: AuthRequestDto,
    ): Response<RegistrationChallengeResponseDto>

    @POST("app/v1/auth/refresh")
    suspend fun refresh(
        @Body request: RefreshRequestDto,
    ): Response<AuthResponseDto>

    @GET("app/v1/auth/me")
    suspend fun me(): Response<AuthUserProfileResponseDto>
}
