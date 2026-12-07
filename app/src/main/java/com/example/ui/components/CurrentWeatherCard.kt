package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrentWeather
import com.example.data.model.LocationItem
import com.example.data.model.TemperatureUnit
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.SunAmber

@Composable
fun CurrentWeatherHeroSection(
    location: LocationItem,
    current: CurrentWeather,
    unit: TemperatureUnit,
    modifier: Modifier = Modifier
) {
    val iconInfo = WeatherIconHelper.getIconInfo(current.condition.iconType)

    // Dynamic Atmospheric Brief
    val atmosphericBrief = when {
        current.uvIndex >= 6.0 -> "High UV radiation index (${String.format("%.1f", current.uvIndex)}). Sunscreen advisable during midday."
        current.precipitationMm > 0.5 -> "Active precipitation detected (${String.format("%.1f", current.precipitationMm)} mm/h). Carry umbrella for outdoor transit."
        current.windSpeedKmh > 30.0 -> "Moderate kinetic air movement (${String.format("%.1f", current.windSpeedKmh)} km/h). Fresh ventilation."
        current.humidityPercent > 70 -> "Elevated atmospheric humidity (${current.humidityPercent}%). Moisture remains high."
        else -> "Stable atmospheric conditions with pleasant ${current.condition.title.lowercase()}."
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .testTag("current_weather_hero_section")
    ) {
        // Location Tag: "📍 Current Location • Uttar Pradesh, India"
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.NearMe,
                contentDescription = null,
                tint = CyanAccent,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (location.isCurrentGps) "Current Location" else "Viewing Location",
                style = MaterialTheme.typography.labelSmall,
                color = CyanAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            val subregion = buildString {
                if (!location.region.isNullOrEmpty()) append(" • ${location.region}")
                if (!location.country.isNullOrEmpty()) append(", ${location.country}")
            }
            if (subregion.isNotEmpty()) {
                Text(
                    text = subregion,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF8FA2B7),
                    fontSize = 12.sp
                )
            }
        }

        // Big City Name: "Pindra"
        Text(
            text = location.name,
            style = MaterialTheme.typography.displayMedium.copy(
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = Color.White
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Giant Temperature with normal horizontal measurements on the right
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Giant Temperature: "29°"
            Text(
                text = unit.format(current.temperatureC),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-2).sp
                ),
                color = Color.White
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Normal horizontal measurements on the right side of temperature
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                // Horizontal Condition row: Icon + Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = iconInfo.icon,
                        contentDescription = null,
                        tint = iconInfo.tint,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = current.condition.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Horizontal Telemetry line: Feels like 29° • ↑ 32° ↓ 22°
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = "Feels ${unit.format(current.feelsLikeC)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFA5B8CC),
                        fontSize = 13.sp,
                        maxLines = 1
                    )

                    Text(
                        text = "•",
                        color = Color(0xFF5D7086),
                        fontSize = 12.sp
                    )

                    Text(
                        text = "↑ ${unit.format(current.maxTempTodayC)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFFB74D),
                        fontSize = 13.sp,
                        maxLines = 1
                    )

                    Text(
                        text = "↓ ${unit.format(current.minTempTodayC)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = CyanAccent,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Full-width horizontal Atmospheric Brief Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0F1B2C),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1B2B3E)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("atmospheric_brief_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Glowing green/cyan status dot
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00E676))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ATMOSPHERIC BRIEF: ",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7E92A7),
                        fontSize = 11.sp,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = atmosphericBrief,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFBACCE0),
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
