package com.transneft.app.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    secondary = BrandSecondary,
    background = HomeBackground,
    surface = HomeCard,
    surfaceVariant = HomeCardAlt,
    outline = LightOutline,
    onBackground = BrandPrimary,
    onSurface = BrandPrimary,
    onSurfaceVariant = LightTextSecondary,
    onPrimary = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkTextPrimary,
    secondary = BrandSecondary,
    background = DarkHomeBackground,
    surface = DarkHomeCard,
    surfaceVariant = DarkHomeCardAlt,
    outline = DarkOutline,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    onSurfaceVariant = DarkTextSecondary,
    onPrimary = DarkHomeBackground
)

@Composable
fun TransneftTheme(
    content: @Composable () -> Unit,
) {
    val darkTheme = isSystemInDarkTheme()

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = TransneftTypography,
        content = content
    )
}
