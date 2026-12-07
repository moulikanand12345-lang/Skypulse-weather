package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrentWeather
import com.example.data.model.LocationItem
import com.example.data.model.TemperatureUnit
import com.example.ui.lenis.LenisMotionEngine
import com.example.ui.theme.CyanAccent
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun DynamicIslandPill(
    currentLocation: LocationItem,
    allLocations: List<LocationItem>,
    currentWeather: CurrentWeather?,
    tempUnit: TemperatureUnit,
    onSwitchToLocation: (LocationItem) -> Unit,
    onSwitchNext: () -> Unit,
    onSwitchPrevious: () -> Unit,
    onOpenLocationsManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val dragOffsetAnim = remember { Animatable(0f) }
    var isExpanded by remember { mutableStateOf(false) }
    var isDraggingAfterLongPress by remember { mutableStateOf(false) }

    val currentIndex = allLocations.indexOfFirst {
        it.latitude == currentLocation.latitude && it.longitude == currentLocation.longitude
    }.let { if (it >= 0) it else 0 }

    val previousLocation = if (allLocations.isNotEmpty()) {
        val prevIdx = if (currentIndex - 1 < 0) allLocations.size - 1 else currentIndex - 1
        allLocations[prevIdx]
    } else null

    val nextLocation = if (allLocations.isNotEmpty()) {
        val nextIdx = (currentIndex + 1) % allLocations.size
        allLocations[nextIdx]
    } else null

    // Lenis spring dimensions: small compact iPhone island (width ~155dp, height 36dp)
    // expanding to a full morphing card (width ~340dp, height ~96dp) on long-press
    val islandWidth by animateDpAsState(
        targetValue = if (isExpanded || isDraggingAfterLongPress) 340.dp else 160.dp,
        animationSpec = LenisMotionEngine.pillSpring(),
        label = "IslandWidth"
    )

    val islandHeight by animateDpAsState(
        targetValue = if (isExpanded && !isDraggingAfterLongPress) 94.dp else 38.dp,
        animationSpec = LenisMotionEngine.pillSpring(),
        label = "IslandHeight"
    )

    val islandCornerRadius by animateDpAsState(
        targetValue = if (isExpanded && !isDraggingAfterLongPress) 24.dp else 19.dp,
        animationSpec = LenisMotionEngine.pillSpring(),
        label = "IslandCornerRadius"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isExpanded || isDraggingAfterLongPress) CyanAccent.copy(alpha = 0.8f) else Color(0x33FFFFFF),
        animationSpec = LenisMotionEngine.smoothTween(),
        label = "IslandBorder"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        // Main iPhone Dynamic Island Capsule
        Box(
            modifier = Modifier
                .offset { IntOffset(dragOffsetAnim.value.roundToInt(), 0) }
                .width(islandWidth)
                .height(islandHeight)
                .shadow(
                    elevation = if (isExpanded || isDraggingAfterLongPress) 16.dp else 6.dp,
                    shape = RoundedCornerShape(islandCornerRadius),
                    ambientColor = Color.Black,
                    spotColor = CyanAccent
                )
                .clip(RoundedCornerShape(islandCornerRadius))
                .background(Color(0xFF000000)) // Pure deep black like real iPhone island
                .border(1.dp, borderColor, RoundedCornerShape(islandCornerRadius))
                .pointerInput(allLocations, currentIndex) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = {
                            isDraggingAfterLongPress = true
                            isExpanded = true
                        },
                        onDragEnd = {
                            val dragDistance = dragOffsetAnim.value
                            isDraggingAfterLongPress = false
                            coroutineScope.launch {
                                if (dragDistance > 55f) {
                                    // Swiped right -> Previous location
                                    onSwitchPrevious()
                                } else if (dragDistance < -55f) {
                                    // Swiped left -> Next location
                                    onSwitchNext()
                                }
                                dragOffsetAnim.animateTo(0f, LenisMotionEngine.pillSpring())
                            }
                        },
                        onDragCancel = {
                            isDraggingAfterLongPress = false
                            coroutineScope.launch {
                                dragOffsetAnim.animateTo(0f, LenisMotionEngine.pillSpring())
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            coroutineScope.launch {
                                val newOffset = (dragOffsetAnim.value + dragAmount.x).coerceIn(-170f, 170f)
                                dragOffsetAnim.snapTo(newOffset)
                            }
                        }
                    )
                }
                .clickable {
                    // Tap also toggles expanded state for accessibility
                    isExpanded = !isExpanded
                }
                .testTag("iphone_dynamic_island")
        ) {
            // Content changes smoothly based on state
            if (isDraggingAfterLongPress) {
                // Dragging / Swiping Feedback view
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (dragOffsetAnim.value > 25f && previousLocation != null) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Release for ${previousLocation.name}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyanAccent,
                            fontSize = 12.sp
                        )
                    } else if (dragOffsetAnim.value < -25f && nextLocation != null) {
                        Text(
                            text = "Release for ${nextLocation.name}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyanAccent,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Swipe ◀ or ▶ to switch cities",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 11.sp
                        )
                    }
                }
            } else if (isExpanded) {
                // Expanded Island view: shows location selector chips & swipe hints
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    // Top header row of expanded island
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(CyanAccent)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SWIPE OR TAP TO SWITCH CITY",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF8FA2B7),
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            )
                        }

                        // Close pill
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E2838))
                                .clickable { isExpanded = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Island",
                                tint = Color(0xFFA5B8CC),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Horizontal locations chips row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(allLocations.take(6)) { loc ->
                            val isCurrent = loc.latitude == currentLocation.latitude && loc.longitude == currentLocation.longitude

                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = if (isCurrent) Color(0xFF19324E) else Color(0xFF131D2A),
                                border = if (isCurrent) androidx.compose.foundation.BorderStroke(1.dp, CyanAccent) else null,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable {
                                        onSwitchToLocation(loc)
                                        isExpanded = false
                                    }
                                    .testTag("island_expanded_city_${loc.name.lowercase().replace(" ", "_")}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isCurrent) {
                                        Icon(
                                            imageVector = Icons.Default.NearMe,
                                            contentDescription = null,
                                            tint = CyanAccent,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = loc.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isCurrent) Color.White else Color(0xFF8FA2B7),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        // "+ Add" button
                        item {
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = Color(0xFF112233),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable {
                                        isExpanded = false
                                        onOpenLocationsManager()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = CyanAccent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "Add",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanAccent,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Compact iPhone Dynamic Island view!
                // Small sleek black pill: [ 📍 Pindra   29° 🟢 ]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Small location pin
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NearMe,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = currentLocation.name,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Right: Live temperature & tiny pulse dot
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (currentWeather != null) {
                            Text(
                                text = tempUnit.format(currentWeather.temperatureC),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        // Tiny glowing green indicator like iPhone camera/activity dot
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00E676))
                        )
                    }
                }
            }
        }
    }
}
