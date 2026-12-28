package com.transneft.app.core.common

import java.nio.charset.Charset

private val windows1251Charset: Charset = Charset.forName("windows-1251")

internal fun String?.apiTextOr(fallback: String): String =
    apiTextOrNull() ?: fallback

internal fun String?.apiTextOrNull(): String? =
    this?.normalizeApiText()?.takeIf { it.isNotBlank() }

internal fun String.normalizeApiText(): String {
    val decoded = runCatching {
        toByteArray(windows1251Charset).toString(Charsets.UTF_8)
    }.getOrNull()

    return when {
        decoded == null || decoded == this -> this
        decoded.hasCyrillic() && looksLikeMojibake() -> decoded
        else -> this
    }
}

private fun String.looksLikeMojibake(): Boolean =
    contains('Р') || contains('С') || contains('Ð') || contains('Ñ')

private fun String.hasCyrillic(): Boolean =
    any { it in '\u0400'..'\u04FF' }
