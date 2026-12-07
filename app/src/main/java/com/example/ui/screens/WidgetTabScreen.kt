package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TouchApp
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
import com.example.data.model.CurrentWeather
import com.example.data.model.LocationItem
import com.example.data.model.TemperatureUnit
import com.example.ui.lenis.LenisMotionEngine
import com.example.ui.theme.CyanAccent
import com.example.ui.widget.WidgetGlowColor
import com.example.ui.widget.WidgetThemeStyle
import com.example.widget.AtmosphereIslandWidgetProvider
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun WidgetTabScreen(
    currentLocation: LocationItem,
    allLocations: List<LocationItem>,
    currentWeather: CurrentWeather?,
    tempUnit: TemperatureUnit,
    modifier: Modifier = Modifier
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
    var isLongPressActive by remember { mutableStateOf(false) }

    // Multi-city weather deck to swipe through
    val previewCards = remember(currentLocation, currentWeather, tempUnit, allLocations) {
        val currTemp = currentWeather?.let { tempUnit.format(it.temperatureC) } ?: "29°"
        val feelsStr = currentWeather?.let { tempUnit.format(it.feelsLikeC) } ?: "32°"
        val highStr = currentWeather?.let { tempUnit.format(it.maxTempTodayC) } ?: "30°"
        val lowStr = currentWeather?.let { tempUnit.format(it.minTempTodayC) } ?: "22°"
        val condStr = currentWeather?.condition?.title ?: "Clear Sky"

        listOf(
            Triple(currentLocation.name, currTemp, condStr),
            Triple("Feels Like", feelsStr, "↑ $highStr • ↓ $lowStr"),
            Triple(allLocations.getOrNull(1)?.name ?: "New York", "18°", "Partly Cloudy"),
            Triple(allLocations.getOrNull(2)?.name ?: "London", "15°", "Light Rain"),
            Triple(allLocations.getOrNull(3)?.name ?: "Tokyo", "22°", "Clear Sky"),
            Triple(allLocations.getOrNull(4)?.name ?: "Varanasi", "31°", "Sunny"),
            Triple(allLocations.getOrNull(5)?.name ?: "Paris", "19°", "Overcast")
        )
    }

    val activeCard = previewCards[previewCardIndex % previewCards.size]
    val cornerShape = if (isCapsuleShape) RoundedCornerShape(percent = 50) else RoundedCornerShape(18.dp)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("widget_tab_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tab Title Header
        item {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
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
                            text = "Island Pill Widget Studio",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Customizable interactive widget for your Android Home Screen",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF8FA2B7),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // INTERACTIVE WIDGET PREVIEW CARD (Long-press & swipe demonstration)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("island_widget_simulator_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF070F1B)),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, selectedGlow.color.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isLongPressActive) selectedGlow.color else Color(0xFF00E676))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isLongPressActive) "SWIPING UNLOCKED" else "LIVE INTERACTIVE PREVIEW",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isLongPressActive) selectedGlow.color else Color(0xFF8FA2B7),
                                fontSize = 10.sp,
                                letterSpacing = 0.6.sp
                            )
                        }

                        Text(
                            text = "${previewCardIndex + 1}/${previewCards.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5D7086)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // THE ISLAND PILL WIDGET
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(dragOffsetAnim.value.roundToInt(), 0) }
                            .widthIn(min = 230.dp, max = 290.dp)
                            .height(48.dp)
                            .shadow(
                                elevation = if (isLongPressActive) 18.dp else 10.dp,
                                shape = cornerShape,
                                spotColor = selectedGlow.color
                            )
                            .clip(cornerShape)
                            .background(selectedTheme.bgBrush)
                            .border(1.8.dp, selectedGlow.color.copy(alpha = if (isLongPressActive) 1f else 0.75f), cornerShape)
                            .pointerInput(previewCards) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        isLongPressActive = true
                                    },
                                    onDragEnd = {
                                        val dist = dragOffsetAnim.value
                                        isLongPressActive = false
                                        coroutineScope.launch {
                                            if (dist > 40f) {
                                                // swiped right -> previous place
                                                previewCardIndex = if (previewCardIndex - 1 < 0) previewCards.size - 1 else previewCardIndex - 1
                                            } else if (dist < -40f) {
                                                // swiped left -> next place
                                                previewCardIndex = (previewCardIndex + 1) % previewCards.size
                                            }
                                            dragOffsetAnim.animateTo(0f, LenisMotionEngine.pillSpring())
                                        }
                                    },
                                    onDragCancel = {
                                        isLongPressActive = false
                                        coroutineScope.launch {
                                            dragOffsetAnim.animateTo(0f, LenisMotionEngine.pillSpring())
                                        }
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        coroutineScope.launch {
                                            val next = (dragOffsetAnim.value + dragAmount.x).coerceIn(-130f, 130f)
                                            dragOffsetAnim.snapTo(next)
                                        }
                                    }
                                )
                            }
                            .clickable {
                                previewCardIndex = (previewCardIndex + 1) % previewCards.size
                            }
                            .testTag("island_pill_preview_interactive")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Left: Place Name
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

                            // Center: Condition or range (if standard/detailed)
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

                            // Right: Temperature & glowing dot
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = activeCard.second,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = selectedGlow.color,
                                    fontSize = 15.sp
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

                    Spacer(modifier = Modifier.height(16.dp))

                    // Gesture Hint
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Long-press & swipe ◀ / ▶ to flip through places & temperatures",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFBACCE0),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // PRIMARY BUTTON: APPLY TO HOME SCREEN
        item {
            Button(
                onClick = {
                    val appWidgetManager = AppWidgetManager.getInstance(context)
                    val myProvider = ComponentName(context, AtmosphereIslandWidgetProvider::class.java)

                    // Update widget with currently selected place & temperature
                    AtmosphereIslandWidgetProvider.updateAllWidgets(
                        context = context,
                        cityName = activeCard.first,
                        temperature = activeCard.second,
                        condition = activeCard.third
                    )

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        if (appWidgetManager.isRequestPinAppWidgetSupported) {
                            appWidgetManager.requestPinAppWidget(myProvider, null, null)
                            Toast.makeText(
                                context,
                                "Pinning Island Widget for ${activeCard.first} (${activeCard.second}) to Home Screen...",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                context,
                                "Widget updated! Long-press Home Screen -> Widgets -> Atmosphere Island.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            context,
                            "Widget configured for ${activeCard.first}! Add it from your Home Screen widgets.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("apply_island_widget_button"),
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
                    text = "Apply Island Widget to Home Screen",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )
            }
        }

        // CUSTOMIZATION CONTROLS
        item {
            Text(
                text = "CUSTOMIZE WIDGET APPEARANCE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7E92A7),
                letterSpacing = 0.6.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1A2C))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // 1. Background Material
                    Text(
                        text = "Background Material",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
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

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color(0xFF1B2B3E))
                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. Accent Aura Glow
                    Text(
                        text = "Aura Glow Accent",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        WidgetGlowColor.values().forEach { glow ->
                            val isSel = selectedGlow == glow
                            Surface(
                                shape = CircleShape,
                                color = glow.color,
                                border = if (isSel) androidx.compose.foundation.BorderStroke(2.5.dp, Color.White) else null,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable { selectedGlow = glow }
                            ) {}
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color(0xFF1B2B3E))
                    Spacer(modifier = Modifier.height(14.dp))

                    // 3. Corner Shape
                    Text(
                        text = "Capsule Geometry",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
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

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color(0xFF1B2B3E))
                    Spacer(modifier = Modifier.height(14.dp))

                    // 4. Detail Density
                    Text(
                        text = "Information Density",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Compact", "Standard", "Detailed").forEachIndexed { index, label ->
                            FilterChip(
                                selected = infoDetailMode == index,
                                onClick = { infoDetailMode = index },
                                label = { Text(label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = selectedGlow.color.copy(alpha = 0.2f),
                                    selectedLabelColor = selectedGlow.color
                                )
                            )
                        }
                    }
                }
            }
        }

        // How to use on Android home screen instruction card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF091422))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "How Home Screen Widgets Work",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "1. Tap 'Apply Island Widget to Home Screen' above to pin automatically.\n2. Or touch & hold any empty spot on your Android home screen, tap 'Widgets', find 'Atmosphere', and drag the Island Pill onto your screen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA5B8CC),
                        fontSize = 11.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
