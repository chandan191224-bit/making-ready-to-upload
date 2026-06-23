package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalContext

val LocalIsDarkTheme = compositionLocalOf { false }

private val DarkColorScheme = darkColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFFFF7A50), // Alive premium coral orange
    onPrimary = androidx.compose.ui.graphics.Color(0xFF5B1A00),
    primaryContainer = androidx.compose.ui.graphics.Color(0xFF8B2C00),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFFFFECE5),
    secondary = androidx.compose.ui.graphics.Color(0xFF94A3B8), // slate-400
    onSecondary = androidx.compose.ui.graphics.Color(0xFF0F172A), // slate-900
    secondaryContainer = androidx.compose.ui.graphics.Color(0xFF1E293B), // slate-800
    onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFFF1F5F9), // slate-100
    tertiary = androidx.compose.ui.graphics.Color(0xFF38BDF8), // Sky blue
    onTertiary = androidx.compose.ui.graphics.Color(0xFF0369A1),
    tertiaryContainer = androidx.compose.ui.graphics.Color(0xFF0C4A6E),
    onTertiaryContainer = androidx.compose.ui.graphics.Color(0xFFE0F2FE),
    background = androidx.compose.ui.graphics.Color(0xFF0B111E), // Premium dark-slate/midnight background
    onBackground = androidx.compose.ui.graphics.Color(0xFFF1F5F9),
    surface = androidx.compose.ui.graphics.Color(0xFF151F32), // Sleek elevated surface color
    onSurface = androidx.compose.ui.graphics.Color(0xFFF8FAFC),
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFF1E293B),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF94A3B8),
    outline = androidx.compose.ui.graphics.Color(0xFF475569),
    outlineVariant = androidx.compose.ui.graphics.Color(0xFF334155),
    error = androidx.compose.ui.graphics.Color(0xFFEF4444),
    onError = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    errorContainer = androidx.compose.ui.graphics.Color(0xFF991B1B),
    onErrorContainer = androidx.compose.ui.graphics.Color(0xFFFEE2E2)
)

private val LightColorScheme = lightColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFFFF5F2E), // Brand coral/orange primary
    onPrimary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    primaryContainer = androidx.compose.ui.graphics.Color(0xFFFFECE5),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF3E1200),
    secondary = androidx.compose.ui.graphics.Color(0xFF334155), // slate-700
    onSecondary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    secondaryContainer = androidx.compose.ui.graphics.Color(0xFFF1F5F9), // slate-100
    onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFF0F172A), // slate-900
    tertiary = androidx.compose.ui.graphics.Color(0xFF0284C7), // Sky blue
    onTertiary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    tertiaryContainer = androidx.compose.ui.graphics.Color(0xFFE0F2FE),
    onTertiaryContainer = androidx.compose.ui.graphics.Color(0xFF0369A1),
    background = androidx.compose.ui.graphics.Color(0xFFF8FAFC), // Beautiful Slate white
    onBackground = androidx.compose.ui.graphics.Color(0xFF0F172A),
    surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    onSurface = androidx.compose.ui.graphics.Color(0xFF0F172A),
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFE2E8F0),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF475569),
    outline = androidx.compose.ui.graphics.Color(0xFF94A3B8),
    outlineVariant = androidx.compose.ui.graphics.Color(0xFFCBD5E1),
    error = androidx.compose.ui.graphics.Color(0xFFDC2626),
    onError = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    errorContainer = androidx.compose.ui.graphics.Color(0xFFFEE2E2),
    onErrorContainer = androidx.compose.ui.graphics.Color(0xFF991B1B)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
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

    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
