package com.transneft.app.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

val ColorScheme.isDarkAppTheme: Boolean
    get() = background.luminance() < 0.5f

val ColorScheme.appMutedText: Color
    get() = onSurfaceVariant

val ColorScheme.appSoftText: Color
    get() = if (isDarkAppTheme) onSurfaceVariant.copy(alpha = 0.82f) else onSurfaceVariant.copy(alpha = 0.9f)

val ColorScheme.appChromeBorder: Color
    get() = if (isDarkAppTheme) outline.copy(alpha = 0.7f) else outline.copy(alpha = 0.85f)

val ColorScheme.appFieldContainer: Color
    get() = if (isDarkAppTheme) surfaceVariant.copy(alpha = 0.9f) else Color.White

val ColorScheme.appSecondarySurface: Color
    get() = if (isDarkAppTheme) surfaceVariant.copy(alpha = 0.92f) else Color.White

val ColorScheme.appSelectedSurface: Color
    get() = if (isDarkAppTheme) primary.copy(alpha = 0.18f) else primary.copy(alpha = 0.10f)

val ColorScheme.appCriticalContainer: Color
    get() = if (isDarkAppTheme) Color(0xFF44212A) else Color(0xFFFFF1F3)

val ColorScheme.appCriticalText: Color
    get() = if (isDarkAppTheme) Color(0xFFFFB4C1) else Color(0xFFB42318)

val ColorScheme.appSuccessContainer: Color
    get() = if (isDarkAppTheme) Color(0xFF173126) else Color(0xFFEAF7EF)

val ColorScheme.appSuccessText: Color
    get() = if (isDarkAppTheme) Color(0xFF98E0B0) else Color(0xFF1F6B3A)

val ColorScheme.appDisabledFill: Color
    get() = if (isDarkAppTheme) outline.copy(alpha = 0.55f) else Color(0xFFB7C4D9)

val ColorScheme.appSeatUnavailable: Color
    get() = if (isDarkAppTheme) outline.copy(alpha = 0.55f) else Color(0xFFE3EAF2)

fun ColorScheme.appPageBackgroundBrush(): Brush =
    Brush.linearGradient(
        colors = if (isDarkAppTheme) {
            listOf(
                Color(0xFF311622),
                Color(0xFF181C33),
                Color(0xFF102744),
                background
            )
        } else {
            listOf(
                Color(0xFFFFE3EA),
                Color(0xFFF8F2FF),
                Color(0xFFE5EEFF),
                background
            )
        }
    )

fun ColorScheme.appChromeBrush(): Brush =
    Brush.horizontalGradient(
        colors = if (isDarkAppTheme) {
            listOf(
                Color(0xCC192638),
                surface.copy(alpha = 0.96f),
                Color(0xCC14253B)
            )
        } else {
            listOf(
                Color(0xFFFDFEFF),
                Color(0xFFF8FBFF),
                Color(0xFFF3F8FF)
            )
        }
    )

fun ColorScheme.appSelectedChromeBrush(): Brush =
    Brush.linearGradient(
        colors = if (isDarkAppTheme) {
            listOf(
                primary.copy(alpha = 0.24f),
                primary.copy(alpha = 0.12f)
            )
        } else {
            listOf(
                Color(0xFFF5F8FF),
                Color(0xFFEAF3FF)
            )
        }
    )

fun ColorScheme.appLogoPlateBrush(): Brush =
    Brush.linearGradient(
        colors = if (isDarkAppTheme) {
            listOf(
                Color(0xFF20385E),
                Color(0xFF162F57),
                Color(0xFF0E2140)
            )
        } else {
            listOf(
                Color(0xFF1B4787),
                Color(0xFF27589F),
                Color(0xFF12386F)
            )
        }
    )
