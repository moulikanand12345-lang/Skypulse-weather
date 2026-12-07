package com.example.ui.theme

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
    primary = CyanAccent,
    onPrimary = DeepNavyDark,
    primaryContainer = SkyBluePrimary,
    onPrimaryContainer = Color.White,
    secondary = SkyBlueLight,
    onSecondary = DeepNavyDark,
    secondaryContainer = SurfaceNavy,
    onSecondaryContainer = Color.White,
    tertiary = SunAmber,
    onTertiary = DeepNavyDark,
    background = DeepNavyDark,
    onBackground = Color.White,
    surface = SurfaceNavy,
    onSurface = Color.White,
    surfaceVariant = CardBackgroundNavy,
    onSurfaceVariant = Color(0xFFBAC7D5),
    error = AlertRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = SkyBluePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1E4FF),
    onPrimaryContainer = Color(0xFF001D36),
    secondary = Color(0xFF00668B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC3E8FF),
    onSecondaryContainer = Color(0xFF001E2C),
    tertiary = SunGold,
    onTertiary = Color.White,
    background = Color(0xFFF4F7FB),
    onBackground = Color(0xFF131B2E),
    surface = Color.White,
    onSurface = Color(0xFF131B2E),
    surfaceVariant = Color(0xFFE5ECF6),
    onSurfaceVariant = Color(0xFF42474E),
    error = AlertRed,
    onError = Color.White
)

@Composable
fun SkyPulseTheme(
    darkTheme: Boolean = true, // Weather apps look best with deep atmospheric contrast by default
    dynamicColor: Boolean = false, // Keep atmospheric sky identity consistent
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
