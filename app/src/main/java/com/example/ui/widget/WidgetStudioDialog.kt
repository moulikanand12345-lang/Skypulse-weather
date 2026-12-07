package com.example.ui.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CurrentWeather
import com.example.data.model.LocationItem
import com.example.data.model.TemperatureUnit
import com.example.ui.lenis.LenisMotionEngine
import com.example.ui.theme.CyanAccent
import com.example.widget.AtmosphereIslandWidgetProvider
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class WidgetThemeStyle(val displayName: String, val bgBrush: Brush) {
    OLED_BLACK("OLED Black", Brush.verticalGradient(listOf(Color(0xFF000000), Color(0xFF050505)))),
    MIDNIGHT_NAVY("Midnight Navy", Brush.verticalGradient(listOf(Color(0xFF0C1626), Color(0xFF14243A)))),
    FROSTED_GLASS("Frosted Glass", Brush.verticalGradient(listOf(Color(0xFF1C2B3E), Color(0xFF121E2D)))),
    CYBER_GLOW("Cyber Dark", Brush.verticalGradient(listOf(Color(0xFF030D18), Color(0xFF081C30))))
}

enum class WidgetGlowColor(val displayName: String, val color: Color) {
    CYAN("Cyan", CyanAccent),
    EMERALD("Emerald", Color(0xFF00E676)),
    AMBER("Amber", Color(0xFFFFB300)),
    ROSE("Rose", Color(0xFFFF4081))
}

@Composable
fun WidgetStudioDialog(
    currentLocation: LocationItem,
    allLocations: List<LocationItem>,
    currentWeather: CurrentWeather?,
    tempUnit: TemperatureUnit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var selectedTheme by remember { mutableStateOf(WidgetThemeStyle.OLED_BLACK) }
    var selectedGlow by remember { mutableStateOf(WidgetGlowColor.CYAN) }
    var isCapsuleShape by remember { mutableStateOf(true) }
    var infoDetailMode by remember { mutableIntStateOf(1) } // 0: Minimal, 1: Standard, 2: Detailed

    // Swipeable widget card index for long-press & swipe demonstration
    var previewCardIndex by remember { mutableIntStateOf(0) }
    val dragOffsetAnim = remember { Animatable(0f) }
    var isLongPressDragging by remember { mutableStateOf(false) }

    val previewCards = remember(currentLocation, currentWeather, tempUnit, allLocations) {
        val tempStr = currentWeather?.let { tempUnit.format(it.temperatureC) } ?: "29°"
        val feelsStr = currentWeather?.let { tempUnit.format(it.feelsLikeC) } ?: "32°"
        val highStr = currentWeather?.let { tempUnit.format(it.maxTempTodayC) } ?: "30°"
        val lowStr = currentWeather?.let { tempUnit.format(it.minTempTodayC) } ?: "22°"
        val condStr = currentWeather?.condition?.title ?: "Clear Sky"

        listOf(
            Triple(currentLocation.name, tempStr, condStr),
            Triple("Feels Like", feelsStr, "↑ $highStr • ↓ $lowStr"),
            Triple("Precipitation", "${currentWeather?.precipitationMm ?: 0.0} mm", "Humidity: ${currentWeather?.humidityPercent ?: 58}%"),
            Triple("Wind & UV", "${currentWeather?.windSpeedKmh ?: 8.0} km/h", "UV Index: ${currentWeather?.uvIndex ?: 6.7}"),
            Triple(allLocations.getOrNull(1)?.name ?: "New York", "18°", "Partly Cloudy"),
            Triple(allLocations.getOrNull(2)?.name ?: "Varanasi", "31°", "Sunny")
        )
    }

    val activeCard = previewCards[previewCardIndex % previewCards.size]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .clip(RoundedCornerShape(28.dp))
                .border(1.5.dp, selectedGlow.color.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
                .testTag("widget_studio_dialog"),
            color = Color(0xFF09121E),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(selectedGlow.color.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Widgets,
                                contentDescription = null,
                                tint = selectedGlow.color,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Island Widget Studio",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Interactive Island Pill for your Home Screen",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF8FA2B7),
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_widget_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF8FA2B7)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // INTERACTIVE HOME SCREEN WIDGET PREVIEW CONTAINER
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF060D15)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E2E44))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "HOME SCREEN SIMULATOR",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5D7188),
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Hold & Swipe to Preview",
                                style = MaterialTheme.typography.labelSmall,
                                color = selectedGlow.color,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Interactive Dynamic Island Widget
                        val cornerShape = if (isCapsuleShape) RoundedCornerShape(percent = 50) else RoundedCornerShape(18.dp)

                        Box(
                            modifier = Modifier
                                .offset { IntOffset(dragOffsetAnim.value.roundToInt(), 0) }
                                .widthIn(min = 220.dp, max = 280.dp)
                                .height(46.dp)
                                .shadow(
                                    elevation = 12.dp,
                                    shape = cornerShape,
                                    spotColor = selectedGlow.color
                                )
                                .clip(cornerShape)
                                .background(selectedTheme.bgBrush)
                                .border(1.5.dp, selectedGlow.color.copy(alpha = 0.75f), cornerShape)
                                .pointerInput(previewCards) {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = {
                                            isLongPressDragging = true
                                        },
                                        onDragEnd = {
                                            val dist = dragOffsetAnim.value
                                            isLongPressDragging = false
                                            coroutineScope.launch {
                                                if (dist > 40f) {
                                                    // swiped right
                                                    previewCardIndex = if (previewCardIndex - 1 < 0) previewCards.size - 1 else previewCardIndex - 1
                                                } else if (dist < -40f) {
                                                    // swiped left
                                                    previewCardIndex = (previewCardIndex + 1) % previewCards.size
                                                }
                                                dragOffsetAnim.animateTo(0f, LenisMotionEngine.pillSpring())
                                            }
                                        },
                                        onDragCancel = {
                                            isLongPressDragging = false
                                            coroutineScope.launch {
                                                dragOffsetAnim.animateTo(0f, LenisMotionEngine.pillSpring())
                                            }
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            coroutineScope.launch {
                                                val next = (dragOffsetAnim.value + dragAmount.x).coerceIn(-120f, 120f)
                                                dragOffsetAnim.snapTo(next)
                                            }
                                        }
                                    )
                                }
                                .clickable {
                                    previewCardIndex = (previewCardIndex + 1) % previewCards.size
                                }
                                .testTag("interactive_widget_preview")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Left: Location Glyph + City
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NearMe,
                                        contentDescription = null,
                                        tint = selectedGlow.color,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = activeCard.first,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        maxLines = 1
                                    )
                                }

                                // Center condition (if mode > 0)
                                if (infoDetailMode > 0) {
                                    Text(
                                        text = activeCard.third,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA5B8CC),
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp),
                                        maxLines = 1
                                    )
                                }

                                // Right: Temp & Status Dot
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = activeCard.second,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = selectedGlow.color,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(selectedGlow.color)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Interaction Tip
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = null,
                                tint = Color(0xFF7E92A7),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Card ${previewCardIndex + 1} of ${previewCards.size} • Long-press and drag horizontally to test swipe",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF7E92A7),
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // CUSTOMIZATION CONTROLS SECTION
                Text(
                    text = "WIDGET CUSTOMIZATION",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF8FA2B7),
                    letterSpacing = 0.6.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 1. Color Palette Selector
                Text(
                    text = "Background Material",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WidgetThemeStyle.values().forEach { theme ->
                        val isSel = selectedTheme == theme
                        FilterChip(
                            selected = isSel,
                            onClick = { selectedTheme = theme },
                            label = { Text(theme.displayName, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = selectedGlow.color.copy(alpha = 0.2f),
                                selectedLabelColor = selectedGlow.color
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 2. Glow Accent Selector
                Text(
                    text = "Accent Aura Color",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WidgetGlowColor.values().forEach { glow ->
                        val isSel = selectedGlow == glow
                        Surface(
                            shape = CircleShape,
                            color = glow.color,
                            border = if (isSel) androidx.compose.foundation.BorderStroke(2.5.dp, Color.White) else null,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable { selectedGlow = glow }
                        ) {}
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3. Shape & Density
                Text(
                    text = "Corner Geometry",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = isCapsuleShape,
                        onClick = { isCapsuleShape = true },
                        label = { Text("Capsule Pill (100%)", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = selectedGlow.color.copy(alpha = 0.2f),
                            selectedLabelColor = selectedGlow.color
                        )
                    )
                    FilterChip(
                        selected = !isCapsuleShape,
                        onClick = { isCapsuleShape = false },
                        label = { Text("Smooth Rounded (18dp)", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = selectedGlow.color.copy(alpha = 0.2f),
                            selectedLabelColor = selectedGlow.color
                        )
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = Color(0xFF1E2E44))
                Spacer(modifier = Modifier.height(16.dp))

                // ACTION: Apply Widget to Android Home Screen
                Button(
                    onClick = {
                        val appWidgetManager = AppWidgetManager.getInstance(context)
                        val myProvider = ComponentName(context, AtmosphereIslandWidgetProvider::class.java)

                        // Update current weather in the widget
                        val tempStr = currentWeather?.let { tempUnit.format(it.temperatureC) } ?: "29°"
                        val condStr = currentWeather?.condition?.title ?: "Clear Sky"
                        AtmosphereIslandWidgetProvider.updateAllWidgets(
                            context = context,
                            cityName = currentLocation.name,
                            temperature = tempStr,
                            condition = condStr
                        )

                        // If Android 8.0+ supported, request system launcher to pin the widget!
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            if (appWidgetManager.isRequestPinAppWidgetSupported) {
                                appWidgetManager.requestPinAppWidget(myProvider, null, null)
                                Toast.makeText(
                                    context,
                                    "Place Atmosphere Island Widget on your Home Screen",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                Toast.makeText(
                                    context,
                                    "Island Widget customized! Long-press your home screen to add it.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        } else {
                            Toast.makeText(
                                context,
                                "Widget ready! Long-press home screen -> Widgets -> Atmosphere.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("apply_widget_to_homescreen_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = selectedGlow.color)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneAndroid,
                        contentDescription = null,
                        tint = Color.Black
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Add Island Widget to Home Screen",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }
    }
}
