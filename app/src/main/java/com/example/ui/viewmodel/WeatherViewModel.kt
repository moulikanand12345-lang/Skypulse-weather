package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.alert.WeatherAlertEngine
import com.example.data.local.WeatherDatabase
import com.example.data.model.HourlyForecastItem
import com.example.data.model.LocationItem
import com.example.data.model.SpeedUnit
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherAlert
import com.example.data.model.WeatherDashboardData
import com.example.data.repository.WeatherRepository
import com.example.util.LocationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    FORECAST,
    INDEXES,
    WIDGET,
    SETTINGS
}

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val data: WeatherDashboardData) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WeatherRepository = WeatherRepository(
        WeatherDatabase.getDatabase(application).savedLocationDao()
    )

    private val _currentTab = MutableStateFlow(AppTab.FORECAST)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _currentLocation = MutableStateFlow(WeatherRepository.DEFAULT_LOCATIONS.first())
    val currentLocation: StateFlow<LocationItem> = _currentLocation.asStateFlow()

    val savedLocations: StateFlow<List<LocationItem>> = repository.savedLocations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isCurrentLocationFavorite = MutableStateFlow(false)
    val isCurrentLocationFavorite: StateFlow<Boolean> = _isCurrentLocationFavorite.asStateFlow()

    private val _selectedDayIndex = MutableStateFlow(0)
    val selectedDayIndex: StateFlow<Int> = _selectedDayIndex.asStateFlow()

    private val _selectedHourItem = MutableStateFlow<HourlyForecastItem?>(null)
    val selectedHourItem: StateFlow<HourlyForecastItem?> = _selectedHourItem.asStateFlow()

    private val _temperatureUnit = MutableStateFlow(TemperatureUnit.CELSIUS)
    val temperatureUnit: StateFlow<TemperatureUnit> = _temperatureUnit.asStateFlow()

    private val _speedUnit = MutableStateFlow(SpeedUnit.KMH)
    val speedUnit: StateFlow<SpeedUnit> = _speedUnit.asStateFlow()

    private val _selectedAlertForDetails = MutableStateFlow<WeatherAlert?>(null)
    val selectedAlertForDetails: StateFlow<WeatherAlert?> = _selectedAlertForDetails.asStateFlow()

    private val _selectedIndexForDetail = MutableStateFlow<com.example.data.model.WeatherIndexItem?>(null)
    val selectedIndexForDetail: StateFlow<com.example.data.model.WeatherIndexItem?> = _selectedIndexForDetail.asStateFlow()

    private val _activeIndexes = MutableStateFlow<List<com.example.data.model.WeatherIndexItem>>(emptyList())
    val activeIndexes: StateFlow<List<com.example.data.model.WeatherIndexItem>> = _activeIndexes.asStateFlow()

    private val _simulatedAlert = MutableStateFlow<WeatherAlert?>(null)
    val simulatedAlert: StateFlow<WeatherAlert?> = _simulatedAlert.asStateFlow()

    private val _isSearchOpen = MutableStateFlow(false)
    val isSearchOpen: StateFlow<Boolean> = _isSearchOpen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<LocationItem>>(emptyList())
    val searchResults: StateFlow<List<LocationItem>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _realTimeAlertsEnabled = MutableStateFlow(true)
    val realTimeAlertsEnabled: StateFlow<Boolean> = _realTimeAlertsEnabled.asStateFlow()

    private val _isSettingsOpen = MutableStateFlow(false)
    val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

    private val _isWidgetStudioOpen = MutableStateFlow(false)
    val isWidgetStudioOpen: StateFlow<Boolean> = _isWidgetStudioOpen.asStateFlow()

    private var searchJob: Job? = null

    init {
        // Initial load with default or GPS location
        viewModelScope.launch {
            val gpsLoc = LocationHelper.getCurrentLocation(getApplication())
            val target = gpsLoc ?: WeatherRepository.DEFAULT_LOCATIONS.first()
            loadWeather(target)
        }
    }

    fun loadWeather(location: LocationItem) {
        viewModelScope.launch {
            _currentLocation.value = location
            _uiState.value = WeatherUiState.Loading
            _selectedDayIndex.value = 0
            _selectedHourItem.value = null
            checkFavoriteStatus(location)

            try {
                val data = repository.fetchWeather(location)
                _uiState.value = WeatherUiState.Success(data)
                // Set default selected hour to first upcoming hour
                val currentHour = data.fiveDayHourly.firstOrNull { it.dayIndex == 0 }
                _selectedHourItem.value = currentHour

                // Generate rich indexes for this location
                val todayHours = data.fiveDayHourly.filter { it.dayIndex == 0 }
                val indexes = com.example.data.model.WeatherIndexCalculator.generateIndexes(
                    current = data.current,
                    todayHours = todayHours,
                    todayDaily = data.fiveDayDaily.firstOrNull()
                )
                _activeIndexes.value = indexes
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error(
                    e.localizedMessage ?: "Failed to load live weather. Please check your internet connection."
                )
            }
        }
    }

    fun selectIndexForDetail(item: com.example.data.model.WeatherIndexItem) {
        _selectedIndexForDetail.value = item
    }

    fun dismissIndexDetail() {
        _selectedIndexForDetail.value = null
    }

    fun getAllLocationsList(): List<LocationItem> {
        val saved = savedLocations.value
        val defaults = WeatherRepository.DEFAULT_LOCATIONS
        val combined = (saved + defaults).distinctBy { "${it.latitude}_${it.longitude}" }
        return combined
    }

    fun switchNextLocation() {
        val list = getAllLocationsList()
        if (list.isEmpty()) return
        val current = _currentLocation.value
        val currentIndex = list.indexOfFirst {
            it.latitude == current.latitude && it.longitude == current.longitude
        }.let { if (it >= 0) it else 0 }

        val nextIndex = (currentIndex + 1) % list.size
        loadWeather(list[nextIndex])
    }

    fun switchPreviousLocation() {
        val list = getAllLocationsList()
        if (list.isEmpty()) return
        val current = _currentLocation.value
        val currentIndex = list.indexOfFirst {
            it.latitude == current.latitude && it.longitude == current.longitude
        }.let { if (it >= 0) it else 0 }

        val prevIndex = if (currentIndex - 1 < 0) list.size - 1 else currentIndex - 1
        loadWeather(list[prevIndex])
    }

    fun refreshWeather() {
        val current = _currentLocation.value
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val data = repository.fetchWeather(current)
                _uiState.value = WeatherUiState.Success(data)
            } catch (e: Exception) {
                // Keep current state if network fails
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun selectDay(index: Int) {
        _selectedDayIndex.value = index
        val currentState = _uiState.value
        if (currentState is WeatherUiState.Success) {
            val hoursForDay = currentState.data.fiveDayHourly.filter { it.dayIndex == index }
            _selectedHourItem.value = hoursForDay.firstOrNull()
        }
    }

    fun selectHour(hour: HourlyForecastItem) {
        _selectedHourItem.value = hour
    }

    fun toggleTemperatureUnit() {
        _temperatureUnit.value = if (_temperatureUnit.value == TemperatureUnit.CELSIUS) {
            TemperatureUnit.FAHRENHEIT
        } else {
            TemperatureUnit.CELSIUS
        }
    }

    fun toggleSpeedUnit() {
        _speedUnit.value = if (_speedUnit.value == SpeedUnit.KMH) {
            SpeedUnit.MPH
        } else {
            SpeedUnit.KMH
        }
    }

    fun toggleFavoriteCurrentLocation() {
        val loc = _currentLocation.value
        val newFav = !_isCurrentLocationFavorite.value
        viewModelScope.launch {
            repository.toggleFavorite(loc, newFav)
            _isCurrentLocationFavorite.value = newFav
        }
    }

    private suspend fun checkFavoriteStatus(location: LocationItem) {
        _isCurrentLocationFavorite.value = repository.isLocationSaved(location)
    }

    fun openSearch() {
        _isSearchOpen.value = true
        _searchQuery.value = ""
        _searchResults.value = emptyList()
    }

    fun closeSearch() {
        _isSearchOpen.value = false
        _searchQuery.value = ""
        _searchResults.value = emptyList()
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }

        searchJob = viewModelScope.launch {
            _isSearching.value = true
            delay(300) // Debounce typing
            val results = repository.searchLocations(query)
            _searchResults.value = results
            _isSearching.value = false
        }
    }

    fun selectLocationFromSearch(location: LocationItem) {
        closeSearch()
        loadWeather(location)
    }

    fun removeSavedLocation(location: LocationItem) {
        viewModelScope.launch {
            repository.removeLocation(location)
            if (location.latitude == _currentLocation.value.latitude && location.longitude == _currentLocation.value.longitude) {
                _isCurrentLocationFavorite.value = false
            }
        }
    }

    fun openAlertDetails(alert: WeatherAlert) {
        _selectedAlertForDetails.value = alert
    }

    fun dismissAlertDetails() {
        _selectedAlertForDetails.value = null
    }

    fun triggerTestAlert() {
        val testAlert = WeatherAlertEngine.getSampleTestAlert(_currentLocation.value.name)
        _simulatedAlert.value = testAlert
        _selectedAlertForDetails.value = testAlert
    }

    fun dismissSimulatedAlert() {
        _simulatedAlert.value = null
    }

    fun toggleRealTimeAlerts(enabled: Boolean) {
        _realTimeAlertsEnabled.value = enabled
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun openSettings() {
        _currentTab.value = AppTab.SETTINGS
        _isSettingsOpen.value = true
    }

    fun closeSettings() {
        _isSettingsOpen.value = false
    }

    fun openWidgetStudio() {
        _currentTab.value = AppTab.WIDGET
        _isWidgetStudioOpen.value = true
    }

    fun closeWidgetStudio() {
        _isWidgetStudioOpen.value = false
    }

    fun requestGpsLocation(context: android.content.Context) {
        viewModelScope.launch {
            val loc = LocationHelper.getCurrentLocation(context)
            if (loc != null) {
                loadWeather(loc)
            }
        }
    }
}
