package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.Masks
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class WeatherIndexType {
    UV,
    AIR_QUALITY,
    WIND,
    HUMIDITY,
    PRECIPITATION,
    PRESSURE,
    VISIBILITY,
    SOLAR_CYCLE
}

data class WeatherIndexItem(
    val type: WeatherIndexType,
    val title: String,
    val displayValue: String,
    val unit: String,
    val categoryLabel: String,
    val categoryColor: Color,
    val summary: String,
    val icon: ImageVector,
    val gaugeProgress: Float, // 0.0 to 1.0 for visual scale
    val detailedDescription: String,
    val healthAdvice: String,
    val outdoorAdvice: String,
    val scienceExplanation: String,
    val hourlyTrendValues: List<Float> = emptyList() // 24-hr values for chart
)
