package com.example.ui

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.WeatherDashboardData
import com.example.ui.components.AlertDetailsDialog
import com.example.ui.components.AlertsBanner
import com.example.ui.components.AtmosphereTopBar
import com.example.ui.components.CurrentWeatherHeroSection
import com.example.ui.components.FiveDayDailyList
import com.example.ui.components.FiveDayHourlySection
import com.example.ui.components.LocationSearchDialog
import com.example.ui.components.WeatherIndexDetailSheet
import com.example.ui.components.WeatherIndexesAtAGlance
import com.example.ui.lenis.LenisMotionEngine
import com.example.ui.screens.IndexesTabScreen
import com.example.ui.screens.SettingsTabScreen
import com.example.ui.screens.WidgetTabScreen
import com.example.ui.settings.SettingsDialog
import com.example.ui.theme.CyanAccent
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.WeatherUiState
import com.example.ui.viewmodel.WeatherViewModel
import com.example.ui.widget.WidgetStudioDialog

@Composable
fun WeatherHomeScreen(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentLocation by viewModel.currentLocation.collectAsStateWithLifecycle()
    val savedLocations by viewModel.savedLocations.collectAsStateWithLifecycle()
    val selectedDayIndex by viewModel.selectedDayIndex.collectAsStateWithLifecycle()
    val selectedHour by viewModel.selectedHourItem.collectAsStateWithLifecycle()
    val tempUnit by viewModel.temperatureUnit.collectAsStateWithLifecycle()
    val speedUnit by viewModel.speedUnit.collectAsStateWithLifecycle()
    val selectedAlertForDetails by viewModel.selectedAlertForDetails.collectAsStateWithLifecycle()
    val selectedIndexForDetail by viewModel.selectedIndexForDetail.collectAsStateWithLifecycle()
    val activeIndexes by viewModel.activeIndexes.collectAsStateWithLifecycle()
    val simulatedAlert by viewModel.simulatedAlert.collectAsStateWithLifecycle()
    val isSearchOpen by viewModel.isSearchOpen.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val realTimeAlertsEnabled by viewModel.realTimeAlertsEnabled.collectAsStateWithLifecycle()
    val isSettingsOpen by viewModel.isSettingsOpen.collectAsStateWithLifecycle()
    val isWidgetStudioOpen by viewModel.isWidgetStudioOpen.collectAsStateWithLifecycle()

    val allLocations = viewModel.getAllLocationsList()

    // Handle back button on secondary tabs to return to Forecast tab
    BackHandler(enabled = currentTab != AppTab.FORECAST) {
        viewModel.selectTab(AppTab.FORECAST)
    }

    // Permission launcher for Location
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.requestGpsLocation(context)
        }
    }

    // Midnight atmospheric gradient background
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF070F1B),
            Color(0xFF0A1424),
            Color(0xFF08101D)
        )
    )

    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navigationBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF070F1B),
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF070E1A),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .border(
                        BorderStroke(1.dp, Color(0xFF14243A)),
                        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    )
                    .testTag("app_bottom_navigation_bar")
            ) {
                NavigationBarItem(
                    selected = currentTab == AppTab.FORECAST,
                    onClick = { viewModel.selectTab(AppTab.FORECAST) },
                    icon = { Icon(Icons.Default.Cloud, contentDescription = "Forecast") },
                    label = { Text("Forecast", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyanAccent,
                        selectedTextColor = CyanAccent,
                        indicatorColor = CyanAccent.copy(alpha = 0.2f),
                        unselectedIconColor = Color(0xFF6B7E93),
                        unselectedTextColor = Color(0xFF6B7E93)
                    ),
                    modifier = Modifier.testTag("nav_tab_forecast")
                )

                NavigationBarItem(
                    selected = currentTab == AppTab.INDEXES,
                    onClick = { viewModel.selectTab(AppTab.INDEXES) },
                    icon = { Icon(Icons.Default.Analytics, contentDescription = "Indexes") },
                    label = { Text("Indexes", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyanAccent,
                        selectedTextColor = CyanAccent,
                        indicatorColor = CyanAccent.copy(alpha = 0.2f),
                        unselectedIconColor = Color(0xFF6B7E93),
                        unselectedTextColor = Color(0xFF6B7E93)
                    ),
                    modifier = Modifier.testTag("nav_tab_indexes")
                )

                NavigationBarItem(
                    selected = currentTab == AppTab.WIDGET,
                    onClick = { viewModel.selectTab(AppTab.WIDGET) },
                    icon = { Icon(Icons.Default.Widgets, contentDescription = "Widget") },
                    label = { Text("Widget", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyanAccent,
                        selectedTextColor = CyanAccent,
                        indicatorColor = CyanAccent.copy(alpha = 0.2f),
                        unselectedIconColor = Color(0xFF6B7E93),
                        unselectedTextColor = Color(0xFF6B7E93)
                    ),
                    modifier = Modifier.testTag("nav_tab_widget")
                )

                NavigationBarItem(
                    selected = currentTab == AppTab.SETTINGS,
                    onClick = { viewModel.selectTab(AppTab.SETTINGS) },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyanAccent,
                        selectedTextColor = CyanAccent,
                        indicatorColor = CyanAccent.copy(alpha = 0.2f),
                        unselectedIconColor = Color(0xFF6B7E93),
                        unselectedTextColor = Color(0xFF6B7E93)
                    ),
                    modifier = Modifier.testTag("nav_tab_settings")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .background(backgroundBrush)
        ) {
            when (val state = uiState) {
                is WeatherUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = CyanAccent,
                                modifier = Modifier.size(48.dp),
                                strokeWidth = 3.dp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Syncing Atmospheric Telemetry...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF8FA2B7)
                            )
                        }
                    }
                }

                is WeatherUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color(0xFF0E1A2B),
                            border = BorderStroke(1.dp, Color(0xFF1E3048)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(52.dp)
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Atmospheric Data Unavailable",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = Color(0xFF8FA2B7)
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Button(
                                    onClick = { viewModel.loadWeather(currentLocation) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        tint = Color.Black
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Retry Telemetry",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }

                is WeatherUiState.Success -> {
                    val data = state.data
                    val allAlerts = buildList {
                        simulatedAlert?.let { add(it) }
                        addAll(data.activeAlerts)
                    }

                    when (currentTab) {
                        AppTab.FORECAST -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("atmosphere_home_scrollable_list"),
                                contentPadding = PaddingValues(
                                    top = statusBarPadding + 4.dp,
                                    bottom = 24.dp
                                )
                            ) {
                                // 1. Atmosphere Top Bar with Dynamic Island Pill
                                item {
                                    AtmosphereTopBar(
                                        currentLocation = data.location,
                                        allLocations = allLocations,
                                        currentWeather = data.current,
                                        tempUnit = tempUnit,
                                        isRefreshing = isRefreshing,
                                        onSwitchToLocation = { loc -> viewModel.loadWeather(loc) },
                                        onSwitchNext = { viewModel.switchNextLocation() },
                                        onSwitchPrevious = { viewModel.switchPreviousLocation() },
                                        onToggleTempUnit = { viewModel.toggleTemperatureUnit() },
                                        onRefreshClick = { viewModel.refreshWeather() },
                                        onAddCityClick = { viewModel.openSearch() },
                                        onOpenWidgetStudio = { viewModel.selectTab(AppTab.WIDGET) },
                                        onOpenSettings = { viewModel.selectTab(AppTab.SETTINGS) }
                                    )
                                }

                                // 2. Real-Time Severe Alerts Banner
                                item {
                                    AlertsBanner(
                                        alerts = allAlerts,
                                        onAlertClick = { alert -> viewModel.openAlertDetails(alert) },
                                        onTriggerTestAlert = { viewModel.triggerTestAlert() }
                                    )
                                }

                                // 3. Current Weather Hero Section with horizontal normal temperature layout
                                item {
                                    CurrentWeatherHeroSection(
                                        location = data.location,
                                        current = data.current,
                                        unit = tempUnit
                                    )
                                }

                                // 4. 24-Hour Atmospheric Trajectory (Hourly forecast)
                                item {
                                    FiveDayHourlySection(
                                        hourlyItems = data.fiveDayHourly,
                                        dailyItems = data.fiveDayDaily,
                                        selectedDayIndex = selectedDayIndex,
                                        selectedHour = selectedHour,
                                        tempUnit = tempUnit,
                                        speedUnit = speedUnit,
                                        onDaySelected = { dayIdx -> viewModel.selectDay(dayIdx) },
                                        onHourSelected = { hourItem -> viewModel.selectHour(hourItem) }
                                    )
                                }

                                // 5. 7-Day Meteorological Outlook
                                item {
                                    FiveDayDailyList(
                                        dailyItems = data.fiveDayDaily,
                                        selectedDayIndex = selectedDayIndex,
                                        tempUnit = tempUnit,
                                        onDayClick = { dayIdx -> viewModel.selectDay(dayIdx) }
                                    )
                                }

                                // 6. Atmospheric Indexes At A Glance (Scroll down to see all, click for detail)
                                item {
                                    WeatherIndexesAtAGlance(
                                        indexes = activeIndexes,
                                        onSelectIndex = { indexItem ->
                                            viewModel.selectIndexForDetail(indexItem)
                                        }
                                    )
                                }

                                // 7. Footer
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 16.dp, bottom = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Atmosphere • Powered by Lenis Fluid Motion Engine",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF4C5D70),
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }

                        AppTab.INDEXES -> {
                            Box(modifier = Modifier.padding(top = statusBarPadding)) {
                                IndexesTabScreen(
                                    location = data.location,
                                    currentWeather = data.current,
                                    indexes = activeIndexes,
                                    onSelectIndex = { indexItem ->
                                        viewModel.selectIndexForDetail(indexItem)
                                    }
                                )
                            }
                        }

                        AppTab.WIDGET -> {
                            Box(modifier = Modifier.padding(top = statusBarPadding)) {
                                WidgetTabScreen(
                                    currentLocation = currentLocation,
                                    allLocations = allLocations,
                                    currentWeather = data.current,
                                    tempUnit = tempUnit
                                )
                            }
                        }

                        AppTab.SETTINGS -> {
                            Box(modifier = Modifier.padding(top = statusBarPadding)) {
                                SettingsTabScreen(
                                    currentLocation = currentLocation,
                                    currentWeather = data.current,
                                    tempUnit = tempUnit,
                                    speedUnit = speedUnit,
                                    realTimeAlertsEnabled = realTimeAlertsEnabled,
                                    onToggleTempUnit = { viewModel.toggleTemperatureUnit() },
                                    onToggleSpeedUnit = { viewModel.toggleSpeedUnit() },
                                    onToggleAlerts = { enabled -> viewModel.toggleRealTimeAlerts(enabled) },
                                    onNavigateToWidgetTab = { viewModel.selectTab(AppTab.WIDGET) },
                                    onTriggerTestAlert = { viewModel.triggerTestAlert() }
                                )
                            }
                        }
                    }
                }
            }

            // Active Alert Details Dialog
            selectedAlertForDetails?.let { alert ->
                AlertDetailsDialog(
                    alert = alert,
                    onDismiss = { viewModel.dismissAlertDetails() }
                )
            }

            // Weather Index Detailed Page / Dialog with 24-hour Dynamic Precipitation Probability Line Chart
            selectedIndexForDetail?.let { indexItem ->
                val hourlyList = (uiState as? WeatherUiState.Success)?.data?.fiveDayHourly ?: emptyList()
                WeatherIndexDetailSheet(
                    indexItem = indexItem,
                    hourlyForecast = hourlyList,
                    onDismiss = { viewModel.dismissIndexDetail() }
                )
            }

            // Global City Search Dialog
            if (isSearchOpen) {
                LocationSearchDialog(
                    searchQuery = searchQuery,
                    searchResults = searchResults,
                    isSearching = isSearching,
                    savedLocations = savedLocations,
                    onQueryChange = { query -> viewModel.onSearchQueryChanged(query) },
                    onSelectLocation = { loc -> viewModel.selectLocationFromSearch(loc) },
                    onRemoveSavedLocation = { loc -> viewModel.removeSavedLocation(loc) },
                    onDismiss = { viewModel.closeSearch() }
                )
            }

            // Standalone Settings Dialog (if opened as modal)
            if (isSettingsOpen) {
                SettingsDialog(
                    tempUnit = tempUnit,
                    speedUnit = speedUnit,
                    realTimeAlertsEnabled = realTimeAlertsEnabled,
                    onToggleTempUnit = { viewModel.toggleTemperatureUnit() },
                    onToggleSpeedUnit = { viewModel.toggleSpeedUnit() },
                    onToggleAlerts = { enabled -> viewModel.toggleRealTimeAlerts(enabled) },
                    onOpenWidgetStudio = { viewModel.selectTab(AppTab.WIDGET) },
                    onTriggerTestAlert = { viewModel.triggerTestAlert() },
                    onDismiss = { viewModel.closeSettings() }
                )
            }

            // Standalone Widget Studio Dialog (if opened as modal)
            if (isWidgetStudioOpen) {
                val currWeather = (uiState as? WeatherUiState.Success)?.data?.current
                WidgetStudioDialog(
                    currentLocation = currentLocation,
                    allLocations = allLocations,
                    currentWeather = currWeather,
                    tempUnit = tempUnit,
                    onDismiss = { viewModel.closeWidgetStudio() }
                )
            }
        }
    }
}
