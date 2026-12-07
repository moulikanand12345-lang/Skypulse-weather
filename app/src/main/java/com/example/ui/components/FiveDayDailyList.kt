package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyForecastItem
import com.example.data.model.TemperatureUnit
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.SunAmber

@Composable
fun FiveDayDailyList(
    dailyItems: List<DailyForecastItem>,
    selectedDayIndex: Int,
    tempUnit: TemperatureUnit,
    onDayClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val overallMin = dailyItems.minOfOrNull { it.minTempC } ?: 15.0
    val overallMax = dailyItems.maxOfOrNull { it.maxTempC } ?: 35.0
    val totalRange = (overallMax - overallMin).coerceAtLeast(1.0)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("meteorological_outlook_section")
    ) {
        // Section Header matching screenshot: "📅 7-DAY METEOROLOGICAL OUTLOOK"
        Row(
            modifier = Modifier.padding(bottom = 10.dp, start = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = Color(0xFF7E92A7),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "7-DAY METEOROLOGICAL OUTLOOK",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF8FA2B7),
                fontSize = 11.sp,
                letterSpacing = 0.6.sp
            )
        }

        // Outlook Card Container matching screenshot
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0F1A2A),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1B283A)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                dailyItems.take(7).forEachIndexed { index, day ->
                    val isSelected = selectedDayIndex == index
                    val iconInfo = WeatherIconHelper.getIconInfo(day.condition.iconType)

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) Color(0xFF1A2A3D) else Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDayClick(index) }
                            .padding(vertical = 3.dp)
                            .testTag("daily_outlook_row_$index")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Day Name: "Today", "Thu", etc.
                            Text(
                                text = if (index == 0) "Today" else day.dayOfWeek.take(3),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (index == 0) CyanAccent else Color.White,
                                modifier = Modifier.width(68.dp)
                            )

                            // Weather Icon + Condition description + Rain%
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1.3f)
                            ) {
                                Icon(
                                    imageVector = iconInfo.icon,
                                    contentDescription = null,
                                    tint = iconInfo.tint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = day.condition.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFA5B8CC),
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                                if (day.precipitationProbability > 0) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.WaterDrop,
                                            contentDescription = null,
                                            tint = CyanAccent,
                                            modifier = Modifier.size(9.dp)
                                        )
                                        Spacer(modifier = Modifier.width(1.dp))
                                        Text(
                                            text = "${day.precipitationProbability}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyanAccent,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            // Min Temp: e.g. 22°
                            Text(
                                text = tempUnit.format(day.minTempC),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF8FA2B7),
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                modifier = Modifier.width(36.dp)
                            )

                            // Gradient Temperature Span Bar
                            Box(
                                modifier = Modifier
                                    .weight(1.1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(0xFF1B283A))
                            ) {
                                val startFraction = ((day.minTempC - overallMin) / totalRange).toFloat().coerceIn(0f, 0.9f)
                                val endFraction = ((day.maxTempC - overallMin) / totalRange).toFloat().coerceIn(0.1f, 1f)

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = endFraction)
                                        .padding(start = (startFraction * 60).dp.coerceAtLeast(0.dp))
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    Color(0xFF00B0FF),
                                                    Color(0xFFFFD54F),
                                                    Color(0xFFFF7043)
                                                )
                                            )
                                        )
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            // Max Temp: e.g. 30°
                            Text(
                                text = tempUnit.format(day.maxTempC),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp,
                                modifier = Modifier.width(36.dp)
                            )
                        }
                    }

                    if (index < dailyItems.take(7).size - 1) {
                        HorizontalDivider(
                            color = Color(0xFF162334),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
