package com.transneft.app.feature.auth.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.security.GeneralSecurityException
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

private const val AUTH_PREFS_FILE_NAME = "auth_secure_prefs"
private const val AUTH_PREFS_FALLBACK_FILE_NAME = "auth_fallback_prefs"
private val hasRecoveredEncryptedPrefs = AtomicBoolean(false)

@Singleton
class AuthTokenStorage @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val preferences: SharedPreferences
    private val authState = MutableStateFlow(false)

    init {
        preferences = createSecurePreferences(context)

        authState.value = !preferences.getString(KEY_ACCESS_TOKEN, null).isNullOrBlank()
    }

    fun observeAuthorizationState(): Flow<Boolean> = authState.asStateFlow()

    fun getAccessToken(): String? = preferences.getString(KEY_ACCESS_TOKEN, null)
    fun getRefreshToken(): String? = preferences.getString(KEY_REFRESH_TOKEN, null)

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        saveTokensSync(accessToken, refreshToken)
    }

    fun saveTokensSync(accessToken: String, refreshToken: String) {
        preferences.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .apply()

        authState.value = true
    }

    suspend fun clearTokens() {
        clearTokensSync()
    }

    fun clearTokensSync() {
        preferences.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .apply()

        authState.value = false
    }

    private companion object {
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
    }
}

private fun createSecurePreferences(context: Context): SharedPreferences {
    return runCatching {
        createEncryptedPreferences(context)
    }.getOrElse { error ->
        if (!shouldRecoverEncryptedPrefs(error) || !hasRecoveredEncryptedPrefs.compareAndSet(false, true)) {
            return@getOrElse createFallbackPreferences(context)
        }

        context.deleteSharedPreferences(AUTH_PREFS_FILE_NAME)
        clearSharedPreferences(context, AUTH_PREFS_FILE_NAME)

        runCatching {
            createEncryptedPreferences(context)
        }.getOrElse {
            createFallbackPreferences(context)
        }
    }
}

private fun shouldRecoverEncryptedPrefs(error: Throwable): Boolean {
    if (error is GeneralSecurityException || error is IOException) {
        return true
    }

    var current: Throwable? = error
    while (current != null) {
        if (current is GeneralSecurityException || current is IOException) {
            return true
        }
        current = current.cause
    }

    return false
}

private fun createEncryptedPreferences(context: Context): SharedPreferences {
    val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    return EncryptedSharedPreferences.create(
        context,
        AUTH_PREFS_FILE_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
}

private fun createFallbackPreferences(context: Context): SharedPreferences {
    return context.getSharedPreferences(AUTH_PREFS_FALLBACK_FILE_NAME, Context.MODE_PRIVATE)
}

private fun clearSharedPreferences(context: Context, fileName: String) {
    context.getSharedPreferences(fileName, Context.MODE_PRIVATE)
        .edit()
        .clear()
        .commit()
}
