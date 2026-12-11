package com.jrs.zaragozabusnav.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ZgzPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E293B),
    onPrimaryContainer = Color.White,
    secondary = ZgzSecondary,
    onSecondary = Color.White,
    tertiary = ZgzSecondary,
    background = Color(0xFF0B132B),
    surface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFF1E293B),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFF94A3B8),
    error = ZgzAccentAlert,
    onError = Color.White,
    outline = Color(0xFF334155)
)

private val LightColorScheme = lightColorScheme(
    primary = ZgzPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3EDF7),
    onPrimaryContainer = ZgzPrimary,
    secondary = ZgzSecondary,
    onSecondary = Color.White,
    tertiary = ZgzSecondary,
    background = ZgzBackground,
    surface = ZgzSurface,
    surfaceVariant = Color(0xFFE9EEF4),
    onBackground = ZgzText,
    onSurface = ZgzText,
    onSurfaceVariant = Color(0xFF5A6B85),
    error = ZgzAccentAlert,
    onError = Color.White,
    outline = Color(0xFFCBD5E1)
)

@Composable
fun BCNBusNavTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
