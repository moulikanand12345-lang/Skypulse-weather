package com.example.data.model

enum class TemperatureUnit(val symbol: String) {
    CELSIUS("°C"),
    FAHRENHEIT("°F");

    fun convert(tempC: Double): Double = when (this) {
        CELSIUS -> tempC
        FAHRENHEIT -> (tempC * 9 / 5) + 32
    }

    fun format(tempC: Double): String = "${Math.round(convert(tempC))}$symbol"
}

enum class SpeedUnit(val label: String) {
    KMH("km/h"),
    MPH("mph");

    fun convert(speedKmh: Double): Double = when (this) {
        KMH -> speedKmh
        MPH -> speedKmh * 0.621371
    }

    fun format(speedKmh: Double): String = String.format("%.1f %s", convert(speedKmh), label)
}

enum class AlertSeverity(val displayName: String, val levelPriority: Int) {
    WARNING("Severe Warning", 3),
    WATCH("Weather Watch", 2),
    ADVISORY("Advisory", 1),
    ALL_CLEAR("Normal Conditions", 0)
}

data class WeatherAlert(
    val id: String,
    val title: String,
    val severity: AlertSeverity,
    val description: String,
    val instruction: String,
    val effectiveTime: String,
    val expiresTime: String,
    val triggeringMetric: String,
    val issuedBy: String = "SkyPulse National Weather Service Feed"
)

data class WeatherCondition(
    val code: Int,
    val title: String,
    val description: String,
    val iconType: ConditionIconType
)

enum class ConditionIconType {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY_DAY,
    PARTLY_CLOUDY_NIGHT,
    CLOUDY,
    FOG,
    DRIZZLE,
    RAIN_SHOWERS,
    HEAVY_RAIN,
    SNOW,
    THUNDERSTORM,
    WINDY
}

data class CurrentWeather(
    val temperatureC: Double,
    val feelsLikeC: Double,
    val humidityPercent: Int,
    val condition: WeatherCondition,
    val isDay: Boolean,
    val precipitationMm: Double,
    val windSpeedKmh: Double,
    val windGustsKmh: Double,
    val windDirectionDegrees: Int,
    val pressureHpa: Double,
    val uvIndex: Double,
    val cloudCoverPercent: Int,
    val timeIso: String,
    val minTempTodayC: Double,
    val maxTempTodayC: Double
)

data class HourlyForecastItem(
    val dateTimeIso: String,
    val formattedHour: String,
    val formattedDate: String,
    val dayIndex: Int, // 0 to 4 (5 days)
    val temperatureC: Double,
    val feelsLikeC: Double,
    val condition: WeatherCondition,
    val precipitationProbability: Int,
    val precipitationMm: Double,
    val windSpeedKmh: Double,
    val windGustsKmh: Double,
    val humidityPercent: Int,
    val uvIndex: Double,
    val pressureHpa: Double,
    val visibilityKm: Double,
    val cloudCoverPercent: Int,
    val isDay: Boolean
)

data class DailyForecastItem(
    val dateIso: String,
    val dayOfWeek: String,
    val formattedDate: String,
    val dayIndex: Int,
    val condition: WeatherCondition,
    val minTempC: Double,
    val maxTempC: Double,
    val precipitationProbability: Int,
    val precipitationSumMm: Double,
    val maxUvIndex: Double,
    val maxWindSpeedKmh: Double,
    val sunrise: String,
    val sunset: String
)

data class LocationItem(
    val name: String,
    val country: String,
    val region: String? = null,
    val latitude: Double,
    val longitude: Double,
    val isCurrentGps: Boolean = false,
    val isFavorite: Boolean = false
)

data class WeatherDashboardData(
    val location: LocationItem,
    val current: CurrentWeather,
    val fiveDayHourly: List<HourlyForecastItem>,
    val fiveDayDaily: List<DailyForecastItem>,
    val activeAlerts: List<WeatherAlert>,
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)
