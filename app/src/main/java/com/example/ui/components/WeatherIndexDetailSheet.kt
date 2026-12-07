package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.HourlyForecastItem
import com.example.data.model.WeatherIndexItem
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.RainBlue

@Composable
fun WeatherIndexDetailSheet(
    indexItem: WeatherIndexItem,
    hourlyForecast: List<HourlyForecastItem>,
    onDismiss: () -> Unit
) {
    val next24Hours = remember(hourlyForecast) {
        hourlyForecast.take(24)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .clip(RoundedCornerShape(28.dp))
                .border(1.5.dp, indexItem.categoryColor.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
                .testTag("weather_index_detail_dialog"),
            color = Color(0xFF0A1320),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(indexItem.categoryColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = indexItem.icon,
                                contentDescription = null,
                                tint = indexItem.categoryColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = indexItem.categoryColor.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = indexItem.categoryLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = indexItem.categoryColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = indexItem.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_index_detail_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF8FA2B7)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Hero Index Metric Display
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111E30))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Current Telemetry",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF7E92A7)
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = indexItem.displayValue,
                                        style = MaterialTheme.typography.displayMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = indexItem.unit,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFF8FA2B7),
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = indexItem.categoryColor.copy(alpha = 0.15f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, indexItem.categoryColor)
                            ) {
                                Text(
                                    text = indexItem.categoryLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = indexItem.categoryColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Full Gauge Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF1E2D42))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = indexItem.gaugeProgress.coerceIn(0.05f, 1f))
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(CyanAccent, indexItem.categoryColor)
                                        )
                                    )
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = indexItem.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFBACCE0),
                            lineHeight = 20.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // DYNAMIC LINE CHART: 24-HOUR PROBABILITY OF PRECIPITATION
                PrecipitationProbabilityDynamicLineChart(
                    hours = next24Hours,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = Color(0xFF1E2D42))
                Spacer(modifier = Modifier.height(16.dp))

                // Health & Biometeorology Advice
                DetailSection(
                    icon = Icons.Default.HealthAndSafety,
                    iconTint = Color(0xFF4CAF50),
                    title = "Health & Wellness Guidance",
                    content = indexItem.healthAdvice
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Outdoor & Lifestyle Impact
                DetailSection(
                    icon = Icons.Default.DirectionsRun,
                    iconTint = CyanAccent,
                    title = "Outdoor & Exercise Recommendations",
                    content = indexItem.outdoorAdvice
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Scientific Mechanics
                DetailSection(
                    icon = Icons.Default.Science,
                    iconTint = Color(0xFFAB47BC),
                    title = "Atmospheric Science & Calculation",
                    content = indexItem.scienceExplanation
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Close Button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dismiss_index_detail_sheet_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent)
                ) {
                    Text(
                        text = "Close Telemetry View",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF070E18)
                    )
                }
            }
        }
    }
}

/**
 * Dynamic Line Chart visualizing hourly probability of precipitation (%)
 * for the next 24 hours with interactive touch scrubbing and reference scales.
 */
@Composable
fun PrecipitationProbabilityDynamicLineChart(
    hours: List<HourlyForecastItem>,
    modifier: Modifier = Modifier
) {
    if (hours.isEmpty()) return

    var selectedIndex by remember { mutableIntStateOf(0) }
    val activeHour = hours.getOrNull(selectedIndex) ?: hours.first()

    val maxProb = hours.maxOfOrNull { it.precipitationProbability } ?: 0
    val peakHour = hours.maxByOrNull { it.precipitationProbability }
    val totalRainMm = hours.sumOf { it.precipitationMm }

    val iconInfo = WeatherIconHelper.getIconInfo(activeHour.condition.iconType)

    Card(
        modifier = modifier.testTag("dynamic_precipitation_line_chart_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101B2C)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E3048))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Chart Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(CyanAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "24-Hour Precipitation Line Chart",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Dynamic hourly probability curve",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF7E92A7),
                            fontSize = 10.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (maxProb > 50) Color(0xFF332010) else Color(0xFF152A3E),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (maxProb > 50) Color(0xFFFFB74D) else CyanAccent.copy(alpha = 0.6f)
                    )
                ) {
                    Text(
                        text = "Peak: $maxProb% ${peakHour?.formattedHour?.let { "($it)" } ?: ""}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (maxProb > 50) Color(0xFFFFB74D) else CyanAccent,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Active Inspected Hour Spotlight Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF081220),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1B2C42)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = iconInfo.icon,
                            contentDescription = null,
                            tint = iconInfo.tint,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (selectedIndex == 0) "Now (${activeHour.formattedHour})" else activeHour.formattedHour,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "• ${activeHour.condition.title}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFA5B8CC)
                                )
                            }
                            Text(
                                text = when {
                                    activeHour.precipitationProbability >= 70 -> "High probability: heavy precipitation expected"
                                    activeHour.precipitationProbability >= 40 -> "Moderate probability: scattered showers possible"
                                    activeHour.precipitationProbability > 10 -> "Low probability: isolated moisture bands"
                                    else -> "Zero to negligible precipitation risk"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF6B8097),
                                fontSize = 10.sp
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${activeHour.precipitationProbability}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (activeHour.precipitationProbability > 50) Color(0xFFFFB74D) else CyanAccent
                            )
                        }
                        if (activeHour.precipitationMm > 0) {
                            Text(
                                text = "${String.format("%.1f", activeHour.precipitationMm)} mm/h",
                                style = MaterialTheme.typography.labelSmall,
                                color = RainBlue,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            )
                        } else {
                            Text(
                                text = "Dry window",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF4C5D70),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Canvas Dynamic Line Chart with drag scrub & y-scale labels
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF070E18))
                        .pointerInput(hours) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    val step = size.width / hours.size.toFloat()
                                    selectedIndex = (offset.x / step).toInt().coerceIn(0, hours.size - 1)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val step = size.width / hours.size.toFloat()
                                    selectedIndex = (change.position.x / step).toInt().coerceIn(0, hours.size - 1)
                                }
                            )
                        }
                        .pointerInput(hours) {
                            detectTapGestures { offset ->
                                val step = size.width / hours.size.toFloat()
                                selectedIndex = (offset.x / step).toInt().coerceIn(0, hours.size - 1)
                            }
                        }
                ) {
                    val width = size.width
                    val height = size.height

                    val topPad = 18.dp.toPx()
                    val botPad = 20.dp.toPx()
                    val chartHeight = height - topPad - botPad
                    val stepX = width / (hours.size - 1).coerceAtLeast(1)

                    // Draw reference gridlines: 100%, 75%, 50%, 25%, 0%
                    val dashedEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { fraction ->
                        val y = topPad + (fraction * chartHeight)
                        drawLine(
                            color = Color(0xFF162538),
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashedEffect
                        )
                    }

                    // Compute points for precipitation probability (0% to 100%)
                    val points = hours.mapIndexed { index, hour ->
                        val prob = hour.precipitationProbability.toFloat().coerceIn(0f, 100f)
                        val normY = 1f - (prob / 100f)
                        val x = index * stepX
                        val y = topPad + (normY * chartHeight)
                        Offset(x, y)
                    }

                    if (points.isNotEmpty()) {
                        val path = Path()
                        val fillPath = Path()

                        path.moveTo(points.first().x, points.first().y)
                        fillPath.moveTo(points.first().x, height - botPad)
                        fillPath.lineTo(points.first().x, points.first().y)

                        for (i in 0 until points.size - 1) {
                            val p0 = points[i]
                            val p1 = points[i + 1]
                            val midX = (p0.x + p1.x) / 2
                            path.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                            fillPath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                        }

                        fillPath.lineTo(points.last().x, height - botPad)
                        fillPath.close()

                        // Gradient Area Fill under Curve
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    CyanAccent.copy(alpha = 0.38f),
                                    Color(0xFF007799).copy(alpha = 0.12f),
                                    Color.Transparent
                                ),
                                startY = topPad,
                                endY = height - botPad
                            )
                        )

                        // Smooth Bezier Curve Line
                        drawPath(
                            path = path,
                            color = CyanAccent,
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Highlight Peak Node if > 0
                        val peakIdx = hours.indexOfFirst { it.precipitationProbability == maxProb }
                        if (maxProb > 0 && peakIdx in points.indices) {
                            val peakPt = points[peakIdx]
                            drawCircle(
                                color = Color(0xFFFFB74D).copy(alpha = 0.4f),
                                radius = 7.dp.toPx(),
                                center = peakPt
                            )
                            drawCircle(
                                color = Color(0xFFFFB74D),
                                radius = 3.5.dp.toPx(),
                                center = peakPt
                            )
                        }

                        // Selected Scrubber Vertical Indicator & Glowing Node
                        val selPt = points.getOrNull(selectedIndex) ?: points.first()

                        drawLine(
                            color = CyanAccent.copy(alpha = 0.75f),
                            start = Offset(selPt.x, topPad),
                            end = Offset(selPt.x, height - botPad),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )

                        // Outer glowing circle
                        drawCircle(
                            color = CyanAccent.copy(alpha = 0.35f),
                            radius = 9.dp.toPx(),
                            center = selPt
                        )
                        // Inner solid circle
                        drawCircle(
                            color = Color.White,
                            radius = 4.dp.toPx(),
                            center = selPt
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // X-Axis Hourly Timestamps (Every ~4 hours across 24h)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val markIndices = listOf(0, 4, 8, 12, 16, 20, hours.size - 1).filter { it < hours.size }
                markIndices.forEach { idx ->
                    val hour = hours[idx]
                    val label = if (idx == 0) "Now" else hour.formattedHour
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (idx == selectedIndex) CyanAccent else Color(0xFF6B7E93),
                        fontSize = 10.sp,
                        fontWeight = if (idx == selectedIndex) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Summary Metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Expected 24h: ${String.format("%.1f mm", totalRainMm)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF8FA2B7),
                    fontSize = 11.sp
                )
                Text(
                    text = if (maxProb == 0) "Zero rain projected" else "Rain band probability peak: $maxProb%",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (maxProb > 50) Color(0xFFFFB74D) else CyanAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun DetailSection(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    content: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1A2A))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = content,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFA5B8CC),
                lineHeight = 19.sp
            )
        }
    }
}
