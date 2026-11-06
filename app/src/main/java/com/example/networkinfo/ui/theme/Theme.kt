package com.example.networkinfo.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val TelecomDarkColorScheme = darkColorScheme(
    primary = TelecomPrimary,
    onPrimary = Color.Black,
    secondary = TelecomSecondary,
    onSecondary = Color.White,
    background = TelecomDarkBackground,
    onBackground = TelecomTextPrimary,
    surface = TelecomSurface,
    onSurface = TelecomTextPrimary,
    surfaceVariant = TelecomSurfaceVariant,
    onSurfaceVariant = TelecomTextSecondary,
    error = TelecomError,
    onError = Color.White
)

private val TelecomLightColorScheme = lightColorScheme(
    primary = Color(0xFF007A8C),
    onPrimary = Color.White,
    secondary = Color(0xFF0052CC),
    onSecondary = Color.White,
    background = Color(0xFFF1F5F9),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    error = Color(0xFFD32F2F),
    onError = Color.White
)

@Composable
fun NetworkInfoTheme(
    darkTheme: Boolean = true, // Default to dark-first professional telecom theme
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) TelecomDarkColorScheme else TelecomLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
