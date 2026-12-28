package com.transneft.app.feature.auth.data.remote

import com.transneft.app.feature.auth.data.local.AuthTokenStorage
import com.transneft.app.feature.auth.data.remote.dto.RefreshRequestDto
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.runBlocking

@Singleton
class AuthTokenRefresher @Inject constructor(
    private val authApi: AuthApi,
    private val tokenStorage: AuthTokenStorage,
) {
    private val refreshLock = Any()

    fun refreshAccessToken(failedAccessToken: String?): String? = synchronized(refreshLock) {
        val currentAccessToken = tokenStorage.getAccessToken()
        if (currentAccessToken.isNullOrBlank()) {
            return@synchronized null
        }

        if (!failedAccessToken.isNullOrBlank() && failedAccessToken != currentAccessToken) {
            return@synchronized currentAccessToken
        }

        val refreshToken = tokenStorage.getRefreshToken()
        if (refreshToken.isNullOrBlank()) {
            tokenStorage.clearTokensSync()
            return@synchronized null
        }

        runCatching {
            runBlocking {
                authApi.refresh(
                    request = RefreshRequestDto(refreshToken = refreshToken)
                )
            }
        }.fold(
            onSuccess = { response ->
                if (!response.isSuccessful) {
                    tokenStorage.clearTokensSync()
                    null
                } else {
                    val tokens = response.body()?.data?.tokens
                    if (tokens == null) {
                        tokenStorage.clearTokensSync()
                        null
                    } else {
                        tokenStorage.saveTokensSync(
                            accessToken = tokens.accessToken,
                            refreshToken = tokens.refreshToken
                        )
                        tokens.accessToken
                    }
                }
            },
            onFailure = {
                tokenStorage.clearTokensSync()
                null
            }
        )
    }
}
