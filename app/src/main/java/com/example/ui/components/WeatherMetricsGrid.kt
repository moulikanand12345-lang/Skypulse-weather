package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrentWeather
import com.example.data.model.DailyForecastItem
import com.example.data.model.SpeedUnit
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.RainBlue
import com.example.ui.theme.SunAmber

@Composable
fun WeatherMetricsGrid(
    current: CurrentWeather,
    todayDaily: DailyForecastItem?,
    speedUnit: SpeedUnit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("weather_metrics_grid"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "ATMOSPHERIC TELEMETRY",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        // Row 1: UV Index & Wind
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // UV Index Card
            val uvTier = when {
                current.uvIndex < 3 -> "Low" to Color(0xFF4CAF50)
                current.uvIndex < 6 -> "Moderate" to SunAmber
                current.uvIndex < 8 -> "High" to Color(0xFFFF9800)
                current.uvIndex < 11 -> "Very High" to Color(0xFFFF5252)
                else -> "Extreme" to Color(0xFF9C27B0)
            }

            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.WbSunny,
                iconTint = uvTier.second,
                title = "UV Index",
                value = String.format("%.1f", current.uvIndex),
                subtitle = "${uvTier.first} Radiation Risk",
                extraContent = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = (current.uvIndex.toFloat() / 12f).coerceIn(0.05f, 1f))
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(uvTier.second)
                        )
                    }
                }
            )

            // Wind Card
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Air,
                iconTint = CyanAccent,
                title = "Wind & Gusts",
                value = speedUnit.format(current.windSpeedKmh),
                subtitle = "Gusts up to ${speedUnit.format(current.windGustsKmh)}",
                extraContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Navigation,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier
                                .size(14.dp)
                                .rotate(current.windDirectionDegrees.toFloat())
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${current.windDirectionDegrees}° Bearing",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }

        // Row 2: Humidity & Pressure
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Humidity Card
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.WaterDrop,
                iconTint = RainBlue,
                title = "Humidity",
                value = "${current.humidityPercent}%",
                subtitle = if (current.humidityPercent > 70) "High Moisture / Muggy" else "Comfortable level",
                extraContent = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = (current.humidityPercent / 100f).coerceIn(0f, 1f))
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(RainBlue)
                        )
                    }
                }
            )

            // Barometric Pressure Card
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Compress,
                iconTint = Color(0xFF81C784),
                title = "Pressure",
                value = "${Math.round(current.pressureHpa)} hPa",
                subtitle = if (current.pressureHpa < 1005) "Low (Front approaching)" else "Normal Sea-Level",
                extraContent = {
                    Text(
                        text = "Barometric Equilibrium",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            )
        }

        // Row 3: Sun Cycle & Cloud Cover
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sunrise & Sunset Card
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.WbTwilight,
                iconTint = SunAmber,
                title = "Solar Schedule",
                value = todayDaily?.sunrise ?: "06:15",
                subtitle = "Sunset: ${todayDaily?.sunset ?: "18:45"}",
                extraContent = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Rise: ${todayDaily?.sunrise ?: "06:15"}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Set: ${todayDaily?.sunset ?: "18:45"}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )

            // Cloud Cover & Visibility Card
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Visibility,
                iconTint = Color(0xFF90CAF9),
                title = "Sky & Visibility",
                value = "${current.cloudCoverPercent}% Cloud",
                subtitle = "Precip: ${current.precipitationMm} mm/h",
                extraContent = {
                    Text(
                        text = "Clear Sky Visibility",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            )
        }
    }
}

@Composable
private fun MetricCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    value: String,
    subtitle: String,
    extraContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(iconTint.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(10.dp))

            extraContent()
        }
    }
}
