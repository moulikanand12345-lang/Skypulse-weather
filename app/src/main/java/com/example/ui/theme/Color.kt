package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Primary Sky & Atmospheric Tones
val SkyBluePrimary = Color(0xFF1E88E5)
val SkyBlueLight = Color(0xFF64B5F6)
val DeepNavyDark = Color(0xFF0D1B2A)
val SurfaceNavy = Color(0xFF1B263B)
val CardBackgroundNavy = Color(0xFF162032)
val CardBorderNavy = Color(0xFF2C3E55)

// Accent Tones
val SunAmber = Color(0xFFFFB300)
val SunGold = Color(0xFFFFA000)
val CyanAccent = Color(0xFF00E5FF)
val RainBlue = Color(0xFF4FC3F7)
val AlertRed = Color(0xFFFF5252)
val AlertAmber = Color(0xFFFF9100)
val AlertBlue = Color(0xFF29B6F6)
val SuccessGreen = Color(0xFF4CAF50)

// Gradients for Dynamic Skies
val SunnyDayGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF0D47A1),
        Color(0xFF1976D2),
        Color(0xFF42A5F5)
    )
)

val ClearNightGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF050C1A),
        Color(0xFF0B192C),
        Color(0xFF1E3E62)
    )
)

val CloudySkyGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF1E293B),
        Color(0xFF334155),
        Color(0xFF475569)
    )
)

val RainyStormGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF0F172A),
        Color(0xFF1E293B),
        Color(0xFF2E1065)
    )
)
