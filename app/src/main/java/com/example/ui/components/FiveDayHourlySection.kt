package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyForecastItem
import com.example.data.model.HourlyForecastItem
import com.example.data.model.SpeedUnit
import com.example.data.model.TemperatureUnit
import com.example.ui.lenis.LenisMotionEngine
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.RainBlue
import com.example.ui.theme.SunAmber

@Composable
fun FiveDayHourlySection(
    hourlyItems: List<HourlyForecastItem>,
    dailyItems: List<DailyForecastItem>,
    selectedDayIndex: Int,
    selectedHour: HourlyForecastItem?,
    tempUnit: TemperatureUnit,
    speedUnit: SpeedUnit,
    onDaySelected: (Int) -> Unit,
    onHourSelected: (HourlyForecastItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val dayHours = remember(hourlyItems, selectedDayIndex) {
        hourlyItems.filter { it.dayIndex == selectedDayIndex }
    }

    val activeSelectedHour = selectedHour ?: dayHours.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("atmospheric_trajectory_section")
    ) {
        // Section Title matching screenshot: "🕒 24-HOUR ATMOSPHERIC TRAJECTORY"
        Row(
            modifier = Modifier.padding(bottom = 10.dp, start = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = null,
                tint = Color(0xFF7E92A7),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "24-HOUR ATMOSPHERIC TRAJECTORY",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF8FA2B7),
                fontSize = 11.sp,
                letterSpacing = 0.6.sp
            )
        }

        // 24-Hour Container Card matching screenshot
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0F1A2A),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1B283A)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                // Day Tabs selector if multiple days available
                if (dailyItems.isNotEmpty()) {
                    ScrollableTabRow(
                        selectedTabIndex = selectedDayIndex.coerceIn(0, dailyItems.size - 1),
                        edgePadding = 14.dp,
                        containerColor = Color.Transparent,
                        contentColor = CyanAccent,
                        indicator = { tabPositions ->
                            if (selectedDayIndex < tabPositions.size) {
                                TabRowDefaults.SecondaryIndicator(
                                    Modifier.tabIndicatorOffset(tabPositions[selectedDayIndex]),
                                    color = CyanAccent,
                                    height = 2.5.dp
                                )
                            }
                        },
                        divider = {}
                    ) {
                        dailyItems.take(5).forEachIndexed { index, dayItem ->
                            val isSelected = selectedDayIndex == index
                            Tab(
                                selected = isSelected,
                                onClick = { onDaySelected(index) },
                                modifier = Modifier.testTag("day_tab_$index")
                            ) {
                                Text(
                                    text = if (index == 0) "Today" else dayItem.dayOfWeek,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else Color(0xFF7E92A7),
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // 24-Hour Items Horizontal Scroll matching screenshot format:
                // Now | 4 PM | 5 PM ...
                // Icon
                // 💧 28%
                // 29°
                // 8 km/h
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    itemsIndexed(dayHours) { index, hourItem ->
                        val isSelected = activeSelectedHour?.dateTimeIso == hourItem.dateTimeIso
                        val iconInfo = WeatherIconHelper.getIconInfo(hourItem.condition.iconType)

                        val timeDisplay = if (index == 0 && selectedDayIndex == 0) "Now" else hourItem.formattedHour

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onHourSelected(hourItem) }
                                .background(if (isSelected) Color(0xFF1B2A3E) else Color.Transparent)
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                                .testTag("hour_item_$index")
                        ) {
                            // Hour Time
                            Text(
                                text = timeDisplay,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.White else Color(0xFF8FA2B7),
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Weather Icon
                            Icon(
                                imageVector = iconInfo.icon,
                                contentDescription = null,
                                tint = iconInfo.tint,
                                modifier = Modifier.size(22.dp)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Rain %
                            if (hourItem.precipitationProbability > 0) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.WaterDrop,
                                        contentDescription = null,
                                        tint = CyanAccent,
                                        modifier = Modifier.size(9.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "${hourItem.precipitationProbability}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanAccent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            } else {
                                Text(
                                    text = "-",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF4C5D70),
                                    fontSize = 10.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Temperature
                            Text(
                                text = tempUnit.format(hourItem.temperatureC),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Wind Speed
                            Text(
                                text = speedUnit.format(hourItem.windSpeedKmh),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF7E92A7),
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                // Interactive Lenis Bezier Curve Below Timeline
                if (dayHours.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    HourlyAtmosphericCanvas(
                        hours = dayHours,
                        selectedHour = activeSelectedHour,
                        tempUnit = tempUnit,
                        onSelectHour = onHourSelected,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .padding(horizontal = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HourlyAtmosphericCanvas(
    hours: List<HourlyForecastItem>,
    selectedHour: HourlyForecastItem?,
    tempUnit: TemperatureUnit,
    onSelectHour: (HourlyForecastItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val temps = hours.map { tempUnit.convert(it.temperatureC) }
    val minTemp = (temps.minOrNull() ?: 15.0) - 2.0
    val maxTemp = (temps.maxOrNull() ?: 25.0) + 2.0
    val tempRange = (maxTemp - minTemp).coerceAtLeast(1.0)

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0A1320))
            .pointerInput(hours) {
                detectTapGestures { offset ->
                    val step = size.width / hours.size.toFloat()
                    val index = (offset.x / step).toInt().coerceIn(0, hours.size - 1)
                    onSelectHour(hours[index])
                }
            }
    ) {
        val width = size.width
        val height = size.height
        val stepX = width / (hours.size - 1).coerceAtLeast(1)

        val topPadding = 18.dp.toPx()
        val bottomPadding = 20.dp.toPx()
        val chartHeight = height - topPadding - bottomPadding

        val points = hours.mapIndexed { index, hour ->
            val temp = tempUnit.convert(hour.temperatureC)
            val normalizedY = 1f - ((temp - minTemp) / tempRange).toFloat()
            val x = index * stepX
            val y = topPadding + (normalizedY * chartHeight)
            Offset(x, y)
        }

        if (points.isNotEmpty()) {
            val path = Path()
            val fillPath = Path()

            path.moveTo(points.first().x, points.first().y)
            fillPath.moveTo(points.first().x, height)
            fillPath.lineTo(points.first().x, points.first().y)

            for (i in 0 until points.size - 1) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val midX = (p0.x + p1.x) / 2
                path.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                fillPath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }

            fillPath.lineTo(points.last().x, height)
            fillPath.close()

            // Lenis smooth gradient fill
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        CyanAccent.copy(alpha = 0.22f),
                        Color.Transparent
                    )
                )
            )

            // Bezier stroke line
            drawPath(
                path = path,
                color = CyanAccent,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw glowing node for active hour
            points.forEachIndexed { i, pt ->
                val isSelected = selectedHour?.dateTimeIso == hours[i].dateTimeIso
                if (isSelected) {
                    drawCircle(
                        color = CyanAccent.copy(alpha = 0.35f),
                        radius = 7.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 3.5.dp.toPx(),
                        center = pt
                    )
                }
            }
        }
    }
}
