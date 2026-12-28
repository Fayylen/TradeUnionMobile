package com.transneft.app.core.common

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(private val rawMessage: String) : AppResult<Nothing> {
        val message: String = rawMessage.toUserFacingError()
    }
}

private fun String.toUserFacingError(): String {
    val normalized = lowercase()
    val isTechnicalNetworkError = listOf(
        "http ",
        "http_",
        "404",
        "500",
        "502",
        "503",
        "504",
        "failed to connect",
        "unable to resolve host",
        "timeout",
        "timed out",
        "java.net",
        "socket",
        "connection refused",
        "unexpected end of stream",
    ).any(normalized::contains)

    return if (isTechnicalNetworkError) {
        "Ошибка соединения с сервером"
    } else {
        this
    }
}
