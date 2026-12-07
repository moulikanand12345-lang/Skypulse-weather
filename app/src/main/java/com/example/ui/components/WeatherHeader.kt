package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.FilterDrama
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrentWeather
import com.example.data.model.LocationItem
import com.example.data.model.TemperatureUnit
import com.example.ui.lenis.LenisMotionEngine
import com.example.ui.theme.CyanAccent

@Composable
fun AtmosphereTopBar(
    currentLocation: LocationItem,
    allLocations: List<LocationItem>,
    currentWeather: CurrentWeather?,
    tempUnit: TemperatureUnit,
    isRefreshing: Boolean,
    onSwitchToLocation: (LocationItem) -> Unit,
    onSwitchNext: () -> Unit,
    onSwitchPrevious: () -> Unit,
    onToggleTempUnit: () -> Unit,
    onRefreshClick: () -> Unit,
    onAddCityClick: () -> Unit,
    onOpenWidgetStudio: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var rotationAngle by remember { mutableFloatStateOf(0f) }
    val animatedRotation by animateFloatAsState(
        targetValue = if (isRefreshing) rotationAngle + 360f else rotationAngle,
        animationSpec = LenisMotionEngine.smoothTween(500),
        label = "RefreshRotation"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .testTag("atmosphere_top_bar")
    ) {
        // Centered iPhone Dynamic Island at the top apex
        DynamicIslandPill(
            currentLocation = currentLocation,
            allLocations = allLocations,
            currentWeather = currentWeather,
            tempUnit = tempUnit,
            onSwitchToLocation = onSwitchToLocation,
            onSwitchNext = onSwitchNext,
            onSwitchPrevious = onSwitchPrevious,
            onOpenLocationsManager = onAddCityClick
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Navigation Bar Row: Logo on Left, Actions on Right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Brand Logo: Circle Icon + "Atmosphere" matching screenshot
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onAddCityClick)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0F263F))
                        .border(1.dp, Color(0xFF1E4068), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterDrama,
                        contentDescription = "Atmosphere Logo",
                        tint = CyanAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "Atmosphere",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = (-0.3).sp
                )
            }

            // Right Action Controls matching screenshot: [ °C / °F ] [ ⟳ ] [ + Add City ]
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // °C / °F Unit Pill
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = Color(0xFF0F1A2A),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E2F46)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable(onClick = onToggleTempUnit)
                        .testTag("unit_toggle_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (tempUnit == TemperatureUnit.CELSIUS) "°C" else "°F",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyanAccent,
                            fontSize = 11.sp
                        )
                        Text(
                            text = " / " + if (tempUnit == TemperatureUnit.CELSIUS) "°F" else "°C",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF6B7E93),
                            fontSize = 11.sp
                        )
                    }
                }

                // Refresh Button
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0F1A2A),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E2F46)),
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable {
                            rotationAngle += 360f
                            onRefreshClick()
                        }
                        .testTag("refresh_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Weather",
                            tint = Color(0xFF8FA2B7),
                            modifier = Modifier
                                .size(16.dp)
                                .rotate(animatedRotation)
                        )
                    }
                }

                // "+ Add City" Button
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = Color(0xFF0F1E32),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable(onClick = onAddCityClick)
                        .testTag("add_city_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Add City",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyanAccent,
                            fontSize = 11.sp
                        )
                    }
                }

                // Island Widget Button
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0F1A2A),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E2F46)),
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenWidgetStudio)
                        .testTag("widget_studio_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Widgets,
                            contentDescription = "Island Widget Studio",
                            tint = CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Settings Button
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0F1A2A),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E2F46)),
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSettings)
                        .testTag("settings_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color(0xFFBACCE0),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
